package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DiscountCodeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DiscountCodeJpaRepository extends JpaRepository<DiscountCodeEntity, String> {

    Optional<DiscountCodeEntity> findByIdAndDeletedAtIsNull(String id);

    Optional<DiscountCodeEntity> findByCodeAndDeletedAtIsNull(String code);

    Page<DiscountCodeEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Modifying
    @Query("UPDATE DiscountCodeEntity d SET d.deletedAt = CURRENT_TIMESTAMP WHERE d.id = :id AND d.deletedAt IS NULL")
    void softDeleteById(@Param("id") String id);

    @Query("SELECT d FROM DiscountCodeEntity d LEFT JOIN d.type t " +
           "WHERE d.deletedAt IS NULL " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(d.code) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:typeId IS NULL OR :typeId = '' OR t.id = :typeId) " +
           "AND (:status IS NULL OR :status = '' " +
           "  OR (:status = 'UPCOMING' AND CURRENT_DATE < d.startDate) " +
           "  OR (:status = 'ACTIVE' AND CURRENT_DATE >= d.startDate AND CURRENT_DATE <= d.endDate) " +
           "  OR (:status = 'EXPIRED' AND CURRENT_DATE > d.endDate))")
    Page<DiscountCodeEntity> searchDiscountsAdvanced(
           @Param("keyword") String keyword, 
           @Param("typeId") String typeId, 
           @Param("status") String status, 
           Pageable pageable);
}
