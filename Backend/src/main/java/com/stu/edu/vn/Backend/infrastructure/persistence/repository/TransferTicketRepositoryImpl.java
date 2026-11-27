package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.TransferStatus;
import com.stu.edu.vn.Backend.domain.model.TransferTicket;
import com.stu.edu.vn.Backend.domain.repository.TransferTicketRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.TransferSerialDetailEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.TransferTicketEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.TransferTicketEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TransferTicketRepositoryImpl implements TransferTicketRepository {

    private final TransferTicketJpaRepository jpaRepository;
    private final TransferTicketEntityMapper mapper;
    private final EntityManager entityManager;

    @Override
    public TransferTicket save(TransferTicket transfer) {
        TransferTicketEntity entity = mapper.domainToEntity(transfer);

        if (entity.getSourceWarehouse() != null && entity.getSourceWarehouse().getId() != null) {
            entity.setSourceWarehouse(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarehouseEntity.class,
                    entity.getSourceWarehouse().getId()
            ));
        }
        if (entity.getDestinationWarehouse() != null && entity.getDestinationWarehouse().getId() != null) {
            entity.setDestinationWarehouse(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarehouseEntity.class,
                    entity.getDestinationWarehouse().getId()
            ));
        }
        if (entity.getAdmin() != null && entity.getAdmin().getId() != null) {
            entity.setAdmin(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity.class,
                    entity.getAdmin().getId()
            ));
        }
        if (entity.getOrder() != null && entity.getOrder().getId() != null) {
            entity.setOrder(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderEntity.class,
                    entity.getOrder().getId()
            ));
        }

        if (entity.getDetails() != null) {
            for (TransferSerialDetailEntity detail : entity.getDetails()) {
                detail.setTransfer(entity);
                if (detail.getSerial() != null && detail.getSerial().getId() != null) {
                    detail.setSerial(entityManager.getReference(
                            com.stu.edu.vn.Backend.infrastructure.persistence.entity.InventorySerialEntity.class,
                            detail.getSerial().getId()
                    ));
                }
            }
        }
        
        TransferTicketEntity savedEntity = jpaRepository.save(entity);
        return mapper.entityToDomain(savedEntity);
    }

    @Override
    public Optional<TransferTicket> findById(String id) {
        Optional<TransferTicketEntity> optionalEntity = jpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<TransferTicket> optionalDomain = optionalEntity.map(
                entity -> mapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public PageResult<TransferTicket> findAll(String warehouseId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TransferTicketEntity> entityPage;

        entityPage = jpaRepository.findAllByWarehouseAndDeletedAtIsNull(warehouseId, pageable);

        return new PageResult<>(
                mapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public PageResult<TransferTicket> search(String warehouseId, TransferStatus status, String sortDirection, int page, int size) {
        Sort.Direction direction = Sort.Direction.DESC;
        if ("ASC".equalsIgnoreCase(sortDirection)) {
            direction = Sort.Direction.ASC;
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "createdAt"));
        Page<TransferTicketEntity> entityPage = jpaRepository.searchTransfers(
                warehouseId, status, null, null, pageable);
        
        return new PageResult<>(
                mapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }
}
