package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OriginEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OriginJpaRepository extends JpaRepository<OriginEntity, String> {

    Page<OriginEntity> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<OriginEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByCountryNameAndDeletedAtIsNull(String countryName);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE OriginEntity o SET o.deletedAt = CURRENT_TIMESTAMP WHERE o.id = :id")
    void softDeleteById(@Param("id") String id);
}
