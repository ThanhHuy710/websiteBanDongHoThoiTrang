package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;

public interface ProductVariantJpaRepository extends JpaRepository<ProductVariantEntity, String> {

    @Query("SELECT pv FROM ProductVariantEntity pv WHERE pv.product.id = :productId AND pv.deletedAt IS NULL")
    List<ProductVariantEntity> findAllByProductIdAndDeletedAtIsNull(@Param("productId") String productId);

    @Query("SELECT pv FROM ProductVariantEntity pv WHERE pv.product.id IN :productIds AND pv.deletedAt IS NULL")
    List<ProductVariantEntity> findByProductIdInAndDeletedAtIsNull(@Param("productIds") List<String> productIds);

    Optional<ProductVariantEntity> findByIdAndDeletedAtIsNull(String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT pv FROM ProductVariantEntity pv WHERE pv.id IN :ids AND pv.deletedAt IS NULL ORDER BY pv.id")
    List<ProductVariantEntity> findAllByIdsWithLock(@Param("ids") List<String> ids);

    boolean existsBySkuAndDeletedAtIsNull(String sku);

    Optional<ProductVariantEntity> findBySkuAndDeletedAtIsNull(String sku);

    boolean existsBySkuAndIdNotAndDeletedAtIsNull(String sku, String id);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE ProductVariantEntity pv SET pv.deletedAt = CURRENT_TIMESTAMP WHERE pv.id = :id")
    void softDeleteById(@Param("id") String id);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE ProductVariantEntity pv SET pv.deletedAt = CURRENT_TIMESTAMP " +
           "WHERE pv.product.id = :productId AND pv.deletedAt IS NULL")
    void softDeleteAllByProductId(@Param("productId") String productId);

    @Query("SELECT pv, " +
           "(SELECT COUNT(isr) FROM InventorySerialEntity isr WHERE isr.variant.id = pv.id AND isr.warehouse.id = :warehouseId AND isr.lifeCycleStatus = com.stu.edu.vn.Backend.domain.model.InventorySerialStatus.IN_STOCK AND isr.deletedAt IS NULL) " +
           "FROM ProductVariantEntity pv " +
           "WHERE (:keyword IS NULL OR LOWER(pv.product.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(pv.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND pv.deletedAt IS NULL AND pv.product.deletedAt IS NULL")
    Page<Object[]> findInventoryByWarehouse(@Param("warehouseId") String warehouseId, @Param("keyword") String keyword, Pageable pageable);
}
