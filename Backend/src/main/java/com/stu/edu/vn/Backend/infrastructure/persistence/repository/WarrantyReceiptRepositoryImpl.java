package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import com.stu.edu.vn.Backend.domain.model.WarrantyReceipt;
import com.stu.edu.vn.Backend.domain.repository.WarrantyReceiptRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ElectronicWarrantyEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarrantyReceiptEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.WarrantyReceiptEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WarrantyReceiptRepositoryImpl implements WarrantyReceiptRepository {

    private final WarrantyReceiptJpaRepository jpaRepository;
    private final WarrantyReceiptEntityMapper entityMapper;
    private final EntityManager entityManager;

    @Override
    public PageResult<WarrantyReceipt> findAll(
            String search,
            WarrantyProcessingStatus status,
            String sortDir,
            String branchId,
            int page,
            int size) {
        
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        
        Page<WarrantyReceiptEntity> result = jpaRepository.search(
                search,
                status,
                branchId,
                PageRequest.of(page, size, Sort.by(direction, "receiptDate"))
        );
        return toPageResult(result);
    }

    @Override
    public PageResult<WarrantyReceipt> findByBuyerUserId(String userId, int page, int size) {
        return toPageResult(jpaRepository.findByBuyerUserId(userId, PageRequest.of(page, size)));
    }

    @Override
    public Optional<WarrantyReceipt> findById(String id) {
        return jpaRepository.findByIdAndDeletedAtIsNull(id).map(entityMapper::entityToDomain);
    }

    @Override
    public Optional<WarrantyReceipt> findByIdAndBranchId(String id, String branchId) {
        return jpaRepository.findByIdAndBranchId(id, branchId).map(entityMapper::entityToDomain);
    }

    @Override
    public Optional<String> findSaleBranchIdByWarrantyId(String warrantyId) {
        return jpaRepository.findSaleBranchIdByWarrantyId(warrantyId);
    }

    @Override
    public boolean existsByWarrantyIdAndStatusIn(
            String warrantyId,
            Collection<WarrantyProcessingStatus> statuses) {
        return jpaRepository.existsByWarranty_IdAndProcessingStatusInAndDeletedAtIsNull(
                warrantyId,
                statuses
        );
    }

    @Override
    public boolean existsByOutboundTrackingCode(String outboundTrackingCode) {
        return jpaRepository.existsByOutboundTrackingCode(outboundTrackingCode);
    }

    @Override
    @Transactional
    public WarrantyReceipt save(WarrantyReceipt receipt) {
        WarrantyReceiptEntity entity;
        if (receipt.getId() == null) {
            entity = entityMapper.domainToEntity(receipt);
        } else {
            entity = jpaRepository.findByIdAndDeletedAtIsNull(receipt.getId())
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                            "Warranty receipt not found: " + receipt.getId()
                    ));
            copyMutableFields(receipt, entity);
        }

        entity.setWarranty(entityManager.getReference(
                ElectronicWarrantyEntity.class,
                receipt.getWarrantyId()
        ));
        entity.setReceiverStaff(receipt.getReceiverStaffId() == null
                ? null
                : entityManager.getReference(UserEntity.class, receipt.getReceiverStaffId()));

        return entityMapper.entityToDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional
    public void softDeleteById(String id) {
        jpaRepository.softDeleteById(id);
    }

    private void copyMutableFields(WarrantyReceipt source, WarrantyReceiptEntity target) {
        target.setDefectDescription(source.getDefectDescription());
        target.setClaimType(source.getClaimType());
        target.setAttachedImages(source.getAttachedImages());
        target.setRepairSolution(source.getRepairSolution());
        target.setProcessingStatus(source.getProcessingStatus());
        target.setReceiptDate(source.getReceiptDate());
        target.setRepairLocation(source.getRepairLocation());
        target.setShippingNote(source.getShippingNote());
        target.setOutboundTrackingCode(source.getOutboundTrackingCode());
        target.setEstimatedCost(source.getEstimatedCost());
        target.setDeletedAt(source.getDeletedAt());
    }

    private PageResult<WarrantyReceipt> toPageResult(Page<WarrantyReceiptEntity> page) {
        return new PageResult<>(
                entityMapper.listEntityToDomain(page.getContent()),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }
}
