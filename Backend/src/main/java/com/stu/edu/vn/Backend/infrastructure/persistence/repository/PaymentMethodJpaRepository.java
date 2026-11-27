package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentMethodJpaRepository extends JpaRepository<PaymentMethodEntity, String> {

    Optional<PaymentMethodEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByIdAndDeletedAtIsNull(String id);
}
