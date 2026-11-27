package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.MovementTypeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovementTypeJpaRepository extends JpaRepository<MovementTypeEntity, String> {

    Page<MovementTypeEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT m FROM MovementTypeEntity m WHERE m.deletedAt IS NULL AND (:name IS NULL OR :name = '' OR LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<MovementTypeEntity> searchByName(@Param("name") String name, Pageable pageable);

    Optional<MovementTypeEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE MovementTypeEntity m SET m.deletedAt = CURRENT_TIMESTAMP WHERE m.id = :id")
    void softDeleteById(@Param("id") String id);
}
