package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.InventorySerialEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;

public interface InventorySerialJpaRepository extends JpaRepository<InventorySerialEntity, String> {

    @Query(
            value = """
                    SELECT pv.id AS variantId,
                           pv.sku AS sku,
                           p.name AS productName,
                           COUNT(isr.id) AS totalStock,
                           pv.low_stock_threshold AS lowStockThreshold
                    FROM product_variants pv
                    JOIN products p ON p.id = pv.product_id AND p.deleted_at IS NULL
                    LEFT JOIN inventory_serials isr
                           ON isr.variant_id = pv.id
                          AND isr.life_cycle_status = 'IN_STOCK'
                          AND isr.deleted_at IS NULL
                    WHERE pv.deleted_at IS NULL
                      AND pv.low_stock_threshold IS NOT NULL
                    GROUP BY pv.id, pv.sku, p.name, pv.low_stock_threshold
                    HAVING COUNT(isr.id) <= pv.low_stock_threshold
                    ORDER BY totalStock ASC, pv.sku ASC
                    """,
            countQuery = """
                    SELECT COUNT(*) FROM (
                        SELECT pv.id
                        FROM product_variants pv
                        JOIN products p ON p.id = pv.product_id AND p.deleted_at IS NULL
                        LEFT JOIN inventory_serials isr
                               ON isr.variant_id = pv.id
                              AND isr.life_cycle_status = 'IN_STOCK'
                              AND isr.deleted_at IS NULL
                        WHERE pv.deleted_at IS NULL
                          AND pv.low_stock_threshold IS NOT NULL
                        GROUP BY pv.id, pv.low_stock_threshold
                        HAVING COUNT(isr.id) <= pv.low_stock_threshold
                    ) low_stock_variants
                    """,
            nativeQuery = true)
    Page<LowStockAlertProjection> findLowStockAlerts(Pageable pageable);

    Optional<InventorySerialEntity> findByIdAndDeletedAtIsNull(String id);

    Optional<InventorySerialEntity> findBySerialNumberAndDeletedAtIsNull(String serialNumber);

    List<InventorySerialEntity> findAllBySerialNumberInAndDeletedAtIsNull(List<String> serialNumbers);

    List<InventorySerialEntity> findAllByIdInAndDeletedAtIsNull(List<String> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT isr FROM InventorySerialEntity isr WHERE isr.id IN :ids AND isr.deletedAt IS NULL")
    List<InventorySerialEntity> findAllByIdInWithLock(@Param("ids") List<String> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT isr FROM InventorySerialEntity isr WHERE isr.serialNumber IN :serials AND isr.deletedAt IS NULL")
    List<InventorySerialEntity> findAllBySerialNumberInWithLock(@Param("serials") List<String> serials);

    @Query("SELECT COUNT(isr) FROM InventorySerialEntity isr WHERE isr.variant.id = :variantId AND isr.lifeCycleStatus = :status AND isr.deletedAt IS NULL")
    long countByVariantIdAndLifeCycleStatusAndDeletedAtIsNull(@Param("variantId") String variantId, @Param("status") InventorySerialStatus status);

    @Query("SELECT isr FROM InventorySerialEntity isr WHERE isr.variant.id = :variantId AND (:warehouseId IS NULL OR isr.warehouse.id = :warehouseId) AND isr.lifeCycleStatus = :status AND isr.deletedAt IS NULL")
    List<InventorySerialEntity> findAvailableByVariantAndWarehouse(@Param("variantId") String variantId, @Param("warehouseId") String warehouseId, @Param("status") InventorySerialStatus status);

    @Query("SELECT isr FROM InventorySerialEntity isr WHERE isr.variant.sku = :sku AND (:warehouseId IS NULL OR isr.warehouse.id = :warehouseId) AND isr.lifeCycleStatus = :status AND isr.deletedAt IS NULL")
    List<InventorySerialEntity> findAvailableBySkuAndWarehouse(@Param("sku") String sku, @Param("warehouseId") String warehouseId, @Param("status") InventorySerialStatus status);

    @Query("SELECT isr.warehouse.id, COUNT(isr) FROM InventorySerialEntity isr WHERE isr.variant.id = :variantId AND isr.lifeCycleStatus = :status AND isr.deletedAt IS NULL GROUP BY isr.warehouse.id")
    List<Object[]> countStockGroupedByWarehouse(@Param("variantId") String variantId, @Param("status") InventorySerialStatus status);

    List<InventorySerialEntity> findByVariantIdAndLifeCycleStatusAndDeletedAtIsNull(String variantId, InventorySerialStatus status);

    @EntityGraph(attributePaths = {"variant", "variant.product", "warehouse", "importTicket"})
    @Query(
            value = """
                    SELECT isr FROM InventorySerialEntity isr
                    LEFT JOIN isr.importTicket importTicket
                    LEFT JOIN isr.warehouse warehouse
                    WHERE isr.deletedAt IS NULL
                      AND (:status IS NULL OR isr.lifeCycleStatus = :status)
                      AND (:branchId IS NULL OR isr.warehouse.id IN (
                          SELECT b.warehouse.id FROM BranchEntity b
                          WHERE b.id = :branchId AND b.deletedAt IS NULL
                      ))
                    """,
            countQuery = """
                    SELECT COUNT(isr) FROM InventorySerialEntity isr
                    WHERE isr.deletedAt IS NULL
                      AND (:status IS NULL OR isr.lifeCycleStatus = :status)
                      AND (:branchId IS NULL OR isr.warehouse.id IN (
                          SELECT b.warehouse.id FROM BranchEntity b
                          WHERE b.id = :branchId AND b.deletedAt IS NULL
                      ))
                    """
    )
    Page<InventorySerialEntity> findAllAdvanced(
            @Param("branchId") String branchId,
            @Param("status") InventorySerialStatus status,
            Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE InventorySerialEntity isr SET isr.deletedAt = CURRENT_TIMESTAMP WHERE isr.id = :id")
    void softDeleteById(@Param("id") String id);
}
