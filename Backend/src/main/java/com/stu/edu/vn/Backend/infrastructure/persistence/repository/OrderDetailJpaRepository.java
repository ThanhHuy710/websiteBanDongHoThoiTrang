package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrderDetailJpaRepository extends JpaRepository<OrderDetailEntity, String> {

    @Query("SELECT d FROM OrderDetailEntity d WHERE d.order.id IN :orderIds")
    List<OrderDetailEntity> findByOrderIdInAndDeletedAtIsNull(@Param("orderIds") List<String> orderIds);
}
