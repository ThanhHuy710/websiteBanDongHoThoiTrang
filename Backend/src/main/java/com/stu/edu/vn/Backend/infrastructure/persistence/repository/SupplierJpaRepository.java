package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.SupplierEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SupplierJpaRepository extends JpaRepository<SupplierEntity, String> {
    Page<SupplierEntity> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<SupplierEntity> findByIdAndDeletedAtIsNull(String id);

    @Modifying
    @Query("UPDATE SupplierEntity s SET s.deletedAt = CURRENT_TIMESTAMP WHERE s.id = :id")
    void softDelete(@Param("id") String id);

    @Query("SELECT s FROM SupplierEntity s WHERE s.deletedAt IS NULL AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<SupplierEntity> searchSuppliers(@Param("keyword") String keyword, Pageable pageable);
}
