package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BrandEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BrandJpaRepository extends JpaRepository<BrandEntity, String> {

    Page<BrandEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT b FROM BrandEntity b WHERE b.deletedAt IS NULL AND (:name IS NULL OR :name = '' OR LOWER(b.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<BrandEntity> searchByName(@Param("name") String name, Pageable pageable);

    Optional<BrandEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    boolean existsBySlugAndDeletedAtIsNull(String slug);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE BrandEntity b SET b.deletedAt = CURRENT_TIMESTAMP WHERE b.id = :id")
    void softDeleteById(@Param("id") String id);
}
