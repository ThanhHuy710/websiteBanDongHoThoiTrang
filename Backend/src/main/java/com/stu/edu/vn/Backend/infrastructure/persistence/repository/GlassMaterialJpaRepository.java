package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.GlassMaterialEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GlassMaterialJpaRepository extends JpaRepository<GlassMaterialEntity, String> {

    Page<GlassMaterialEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT g FROM GlassMaterialEntity g WHERE g.deletedAt IS NULL AND (:name IS NULL OR :name = '' OR LOWER(g.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<GlassMaterialEntity> searchByName(@Param("name") String name, Pageable pageable);

    Optional<GlassMaterialEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE GlassMaterialEntity g SET g.deletedAt = CURRENT_TIMESTAMP WHERE g.id = :id")
    void softDeleteById(@Param("id") String id);
}
