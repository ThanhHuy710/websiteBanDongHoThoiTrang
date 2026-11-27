package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DiscountTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiscountTypeJpaRepository extends JpaRepository<DiscountTypeEntity, String> {
    List<DiscountTypeEntity> findByDeletedAtIsNull();
    Optional<DiscountTypeEntity> findByIdAndDeletedAtIsNull(String id);
}
