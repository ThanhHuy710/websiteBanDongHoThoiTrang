package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import java.util.List;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, String> {

    @Query("SELECT DISTINCT p FROM ProductEntity p " +
           "LEFT JOIN p.variants v " +
           "WHERE (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.brand.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:categoryIds IS NULL OR p.category.id IN :categoryIds) AND " +
           "(:brandIds IS NULL OR p.brand.id IN :brandIds) AND " +
           "(:watchTypeIds IS NULL OR p.watchType.id IN :watchTypeIds) AND " +
           "(:movementTypeIds IS NULL OR p.movementType.id IN :movementTypeIds) AND " +
           "(:styleIds IS NULL OR p.style.id IN :styleIds) AND " +
           "(:glassMaterialIds IS NULL OR p.glassMaterial.id IN :glassMaterialIds) AND " +
           "(:dialShapeIds IS NULL OR p.dialShape.id IN :dialShapeIds) AND " +
           "(:strapMaterialId IS NULL OR v.strapMaterial.id = :strapMaterialId) AND " +
           "(:minPrice IS NULL OR v.listedPrice >= :minPrice) AND " +
           "(:maxPrice IS NULL OR v.listedPrice <= :maxPrice) AND " +
           "(p.deletedAt IS NULL)")
    Page<ProductEntity> searchAdvanced(@Param("keyword") String keyword,
                                       @Param("categoryIds") List<String> categoryIds,
                                       @Param("brandIds") List<String> brandIds,
                                       @Param("watchTypeIds") List<String> watchTypeIds, 
                                       @Param("movementTypeIds") List<String> movementTypeIds,
                                       @Param("styleIds") List<String> styleIds,
                                       @Param("glassMaterialIds") List<String> glassMaterialIds,
                                       @Param("dialShapeIds") List<String> dialShapeIds,
                                       @Param("strapMaterialId") String strapMaterialId,
                                       @Param("minPrice") BigDecimal minPrice,
                                       @Param("maxPrice") BigDecimal maxPrice,
                                       Pageable pageable);

    Page<ProductEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("""
            SELECT p.id
            FROM ProductEntity p
            LEFT JOIN OrderDetailEntity od
                ON od.variant.product.id = p.id
                AND od.deletedAt IS NULL
                AND od.order.deletedAt IS NULL
                AND od.order.status = 'DELIVERED'
            WHERE p.deletedAt IS NULL
              AND p.category IS NOT NULL
              AND p.category.deletedAt IS NULL
              AND LOWER(p.category.name) = LOWER('Đồng hồ')
              AND p.watchType IS NOT NULL
              AND p.watchType.deletedAt IS NULL
              AND p.watchType.id = :watchTypeId
            GROUP BY p.id, p.createdAt
            ORDER BY COALESCE(SUM(od.quantity), 0) DESC, p.createdAt DESC, p.id ASC
            """)
    List<String> findTopSellingWatchIds(@Param("watchTypeId") String watchTypeId, Pageable pageable);

    @EntityGraph(attributePaths = {
            "category", "brand", "watchType", "movementType", "dialShape", "style",
            "glassMaterial", "variants", "variants.strapMaterial"
    })
    @Query("SELECT DISTINCT p FROM ProductEntity p WHERE p.id IN :ids AND p.deletedAt IS NULL")
    List<ProductEntity> findAllActiveByIdInWithDetails(@Param("ids") List<String> ids);

    Optional<ProductEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    boolean existsByCategory_IdAndDeletedAtIsNull(String categoryId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE ProductEntity p SET p.deletedAt = CURRENT_TIMESTAMP WHERE p.id = :id")
    void softDeleteById(@Param("id") String id);
}
