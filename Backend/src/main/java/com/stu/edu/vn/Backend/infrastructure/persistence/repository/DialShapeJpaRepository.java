package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DialShapeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DialShapeJpaRepository extends JpaRepository<DialShapeEntity, String> {

    Page<DialShapeEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT d FROM DialShapeEntity d WHERE d.deletedAt IS NULL AND (:name IS NULL OR :name = '' OR LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<DialShapeEntity> searchByName(@Param("name") String name, Pageable pageable);

    Optional<DialShapeEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE DialShapeEntity d SET d.deletedAt = CURRENT_TIMESTAMP WHERE d.id = :id")
    void softDeleteById(@Param("id") String id);
}
