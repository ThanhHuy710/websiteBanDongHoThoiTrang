package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarehouseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WarehouseJpaRepository extends JpaRepository<WarehouseEntity, String> {
    List<WarehouseEntity> findAllByDeletedAtIsNull();
}
