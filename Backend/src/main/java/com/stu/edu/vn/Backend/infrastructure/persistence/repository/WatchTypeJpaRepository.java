package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WatchTypeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WatchTypeJpaRepository extends JpaRepository<WatchTypeEntity, String> {

    Page<WatchTypeEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT e FROM WatchTypeEntity e WHERE e.deletedAt IS NULL AND (:name IS NULL OR :name = '' OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<WatchTypeEntity> searchByName(@Param("name") String name, Pageable pageable);

    Optional<WatchTypeEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE WatchTypeEntity w SET w.deletedAt = CURRENT_TIMESTAMP WHERE w.id = :id")
    void softDeleteById(@Param("id") String id);
}
