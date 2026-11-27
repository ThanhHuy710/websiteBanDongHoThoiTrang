package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.model.LowStockAlert;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.InventorySerialEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.InventorySerialEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.stu.edu.vn.Backend.domain.common.PageResult;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventorySerialRepositoryImpl implements InventorySerialRepository {

    private final InventorySerialJpaRepository inventorySerialJpaRepository;
    private final InventorySerialEntityMapper inventorySerialEntityMapper;
    private final EntityManager entityManager;

    @Override
    public Optional<InventorySerial> findById(String id) {
        Optional<InventorySerialEntity> optionalEntity = inventorySerialJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<InventorySerial> optionalDomain = optionalEntity.map(
                entity -> inventorySerialEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Optional<InventorySerial> findBySerialNumber(String serialNumber) {
        Optional<InventorySerialEntity> optionalEntity = inventorySerialJpaRepository.findBySerialNumberAndDeletedAtIsNull(serialNumber);
        Optional<InventorySerial> optionalDomain = optionalEntity.map(
                entity -> inventorySerialEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    @Transactional
    public InventorySerial save(InventorySerial serial) {
        InventorySerialEntity entity = inventorySerialEntityMapper.domainToEntity(serial);
        attachManagedReferences(entity);
        InventorySerialEntity savedEntity = inventorySerialJpaRepository.save(entity);
        return inventorySerialEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    @Transactional
    public List<InventorySerial> saveAll(List<InventorySerial> serials) {
        List<InventorySerialEntity> entities = serials.stream().map(serial -> {
            InventorySerialEntity entity = inventorySerialEntityMapper.domainToEntity(serial);
            attachManagedReferences(entity);
            return entity;
        }).toList();

        List<InventorySerialEntity> savedEntities = inventorySerialJpaRepository.saveAll(entities);
        return inventorySerialEntityMapper.listEntityToDomain(savedEntities);
    }

    @Override
    public List<InventorySerial> findAllBySerialNumbers(List<String> serialNumbers) {
        return inventorySerialEntityMapper.listEntityToDomain(inventorySerialJpaRepository.findAllBySerialNumberInAndDeletedAtIsNull(serialNumbers));
    }

    @Override
    public List<InventorySerial> findAllBySerialNumbersWithLock(List<String> serialNumbers) {
        return inventorySerialEntityMapper.listEntityToDomain(
                inventorySerialJpaRepository.findAllBySerialNumberInWithLock(serialNumbers));
    }

    @Override
    public long countByVariantIdAndStatus(String variantId, InventorySerialStatus status) {
        return inventorySerialJpaRepository.countByVariantIdAndLifeCycleStatusAndDeletedAtIsNull(variantId, status);
    }

    @Override
    public List<InventorySerial> findAvailableByVariantAndWarehouse(String variantId, String warehouseId, InventorySerialStatus status) {
        return inventorySerialEntityMapper.listEntityToDomain(inventorySerialJpaRepository.findAvailableByVariantAndWarehouse(variantId, warehouseId, status));
    }

    @Override
    public List<InventorySerial> findByVariantIdAndStatus(String variantId, InventorySerialStatus status) {
        return inventorySerialEntityMapper.listEntityToDomain(inventorySerialJpaRepository.findByVariantIdAndLifeCycleStatusAndDeletedAtIsNull(variantId, status));
    }

    @Override
    public PageResult<InventorySerial> findAllAdvanced(
            String branchId,
            InventorySerialStatus status,
            String sortDir,
            int page,
            int size) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDir)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        Sort sort = Sort.by(
                Sort.Order.by("importTicket.importDate").with(direction).nullsLast(),
                Sort.Order.by("id").with(direction)
        );
        Page<InventorySerialEntity> result = inventorySerialJpaRepository.findAllAdvanced(
                branchId,
                status,
                PageRequest.of(page, size, sort)
        );
        return new PageResult<>(
                inventorySerialEntityMapper.listEntityToDomain(result.getContent()),
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    @Override
    public PageResult<LowStockAlert> findLowStockAlerts(int page, int size) {
        Page<LowStockAlertProjection> result = inventorySerialJpaRepository.findLowStockAlerts(
                PageRequest.of(page, size));
        List<LowStockAlert> alerts = result.getContent().stream()
                .map(row -> new LowStockAlert(
                        row.getVariantId(),
                        row.getSku(),
                        row.getProductName(),
                        row.getTotalStock() == null ? 0L : row.getTotalStock(),
                        row.getLowStockThreshold()))
                .toList();
        return new PageResult<>(alerts, result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }

    @Override
    @Transactional
    public void softDeleteById(String id) {
        inventorySerialJpaRepository.softDeleteById(id);
    }

    @Override
    public List<InventorySerial> findAvailableBySkuAndWarehouse(
            String sku, String warehouseId, InventorySerialStatus status) {
        return inventorySerialEntityMapper.listEntityToDomain(
                inventorySerialJpaRepository.findAvailableBySkuAndWarehouse(sku, warehouseId, status));
    }

    @Override
    public Map<String, Long> countStockGroupedByWarehouse(
            String variantId, InventorySerialStatus status) {
        return inventorySerialJpaRepository.countStockGroupedByWarehouse(variantId, status).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Number) row[1]).longValue()
                ));
    }

    @Override
    public List<InventorySerial> findAllByIds(List<String> ids) {
        return inventorySerialEntityMapper.listEntityToDomain(
                inventorySerialJpaRepository.findAllByIdInAndDeletedAtIsNull(ids));
    }

    @Override
    public List<InventorySerial> findAllByIdsWithLock(List<String> ids) {
        return inventorySerialEntityMapper.listEntityToDomain(
                inventorySerialJpaRepository.findAllByIdInWithLock(ids));
    }

    private void attachManagedReferences(InventorySerialEntity entity) {
        if (entity.getVariant() != null && entity.getVariant().getId() != null) {
            entity.setVariant(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity.class,
                    entity.getVariant().getId()));
        }
        if (entity.getWarehouse() != null && entity.getWarehouse().getId() != null) {
            entity.setWarehouse(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarehouseEntity.class,
                    entity.getWarehouse().getId()));
        }
        if (entity.getImportTicket() != null && entity.getImportTicket().getId() != null) {
            entity.setImportTicket(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.ImportTicketEntity.class,
                    entity.getImportTicket().getId()));
        }
    }
}
