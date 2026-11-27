package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.ImportTicket;
import com.stu.edu.vn.Backend.domain.model.ImportTicketDetail;
import com.stu.edu.vn.Backend.domain.repository.ImportTicketRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ImportTicketDetailEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ImportTicketEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.SupplierEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarehouseEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.ImportTicketDetailEntityMapper;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.ImportTicketEntityMapper;
import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ImportTicketRepositoryImpl implements ImportTicketRepository {

    private final ImportTicketJpaRepository importTicketJpaRepository;
    private final ImportTicketDetailJpaRepository importTicketDetailJpaRepository;

    private final ImportTicketEntityMapper importTicketEntityMapper;
    private final ImportTicketDetailEntityMapper importTicketDetailEntityMapper;
    private final EntityManager entityManager;

    @Override
    public PageResult<ImportTicket> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ImportTicketEntity> entityPage = importTicketJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<ImportTicketEntity> importTicketEntities = entityPage.getContent();
        if (importTicketEntities.isEmpty()) {
            return new PageResult<>(java.util.Collections.emptyList(), entityPage.getNumber(), entityPage.getTotalPages(), entityPage.getTotalElements());
        }

        List<String> ticketIds = importTicketEntities.stream().map(ImportTicketEntity::getId).toList();
        List<ImportTicketDetailEntity> allDetails = importTicketDetailJpaRepository.findByImportTicketIdInAndDeletedAtIsNull(ticketIds);

        java.util.Map<String, List<ImportTicketDetail>> detailsMap = new java.util.HashMap<>();
        for (ImportTicketDetailEntity detail : allDetails) {
            String tId = detail.getTicket().getId();
            detailsMap.computeIfAbsent(tId, k -> new java.util.ArrayList<>())
                    .add(importTicketDetailEntityMapper.entityToDomain(detail));
        }

        List<ImportTicket> domainList = new java.util.ArrayList<>();
        for (ImportTicketEntity entity : importTicketEntities) {
            ImportTicket domain = importTicketEntityMapper.entityToDomain(entity);
            domain.setDetails(detailsMap.getOrDefault(entity.getId(), new java.util.ArrayList<>()));
            domainList.add(domain);
        }

        return new PageResult<>(
                domainList,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public Optional<ImportTicket> findById(String id) {
        return importTicketJpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(entity -> {
                    ImportTicket domain = importTicketEntityMapper.entityToDomain(entity);
                    List<ImportTicketDetail> details = entity.getDetails().stream()
                            .map(importTicketDetailEntityMapper::entityToDomain)
                            .toList();
                    domain.setDetails(details);
                    return domain;
                });
    }

    @Override
    public ImportTicket save(ImportTicket importTicket) {
        boolean isExisting = importTicket.getId() != null && importTicketJpaRepository.existsById(importTicket.getId());

        ImportTicketEntity entity;
        if (isExisting) {
            entity = importTicketJpaRepository.findById(importTicket.getId())
                    .orElseThrow(() -> new IllegalStateException("Không tìm thấy phiếu nhập khi cập nhật: " + importTicket.getId()));
            entity.getDetails().clear();
        } else {
            entity = new ImportTicketEntity();
            entity.setImportDate(importTicket.getImportDate());
        }

        entity.setTotalAmount(importTicket.getTotalAmount());
        entity.setNote(importTicket.getNote());
        entity.setDeletedAt(importTicket.getDeletedAt());
        entity.setSupplier(entityManager.getReference(
                SupplierEntity.class,
                importTicket.getSupplier().getId()
        ));
        entity.setReceivingWarehouse(entityManager.getReference(
                WarehouseEntity.class,
                importTicket.getReceivingWarehouse().getId()
        ));
        entity.setAdmin(entityManager.getReference(
                UserEntity.class,
                importTicket.getAdmin().getId()
        ));

        // Thêm chi tiết phiếu nhập
        if (importTicket.getDetails() != null && !importTicket.getDetails().isEmpty()) {
            for (ImportTicketDetail detailDomain : importTicket.getDetails()) {
                ImportTicketDetailEntity detailEntity = importTicketDetailEntityMapper.domainToEntity(detailDomain);
                detailEntity.setTicket(entity);
                if (detailEntity.getVariant() != null && detailEntity.getVariant().getId() != null) {
                    detailEntity.setVariant(entityManager.getReference(
                            com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity.class,
                            detailEntity.getVariant().getId()
                    ));
                }
                entity.getDetails().add(detailEntity);
            }
        }

        ImportTicketEntity savedEntity = importTicketJpaRepository.save(entity);
        ImportTicket savedDomain = importTicketEntityMapper.entityToDomain(savedEntity);

        List<ImportTicketDetail> savedDetails = savedEntity.getDetails().stream()
                .map(importTicketDetailEntityMapper::entityToDomain)
                .toList();
        savedDomain.setDetails(savedDetails);

        return savedDomain;
    }

    @Override
    public void softDeleteById(String id) {
        importTicketJpaRepository.softDeleteById(id);
    }
}
