package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, String> {

    Page<CategoryEntity> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<CategoryEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    boolean existsByNameAndIdNotAndDeletedAtIsNull(String name, String id);

    boolean existsByParent_IdAndDeletedAtIsNull(String parentId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE CategoryEntity c SET c.deletedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    void softDeleteById(@Param("id") String id);
}
