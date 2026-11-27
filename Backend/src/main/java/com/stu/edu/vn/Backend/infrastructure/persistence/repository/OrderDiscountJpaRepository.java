package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderDiscountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderDiscountJpaRepository extends JpaRepository<OrderDiscountEntity, String> {
}
