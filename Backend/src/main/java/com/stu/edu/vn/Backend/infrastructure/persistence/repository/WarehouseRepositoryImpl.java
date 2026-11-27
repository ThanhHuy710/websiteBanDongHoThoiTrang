package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.Warehouse;
import com.stu.edu.vn.Backend.domain.repository.WarehouseRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarehouseEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.WarehouseEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class WarehouseRepositoryImpl implements WarehouseRepository {

    private final WarehouseJpaRepository warehouseJpaRepository;
    private final WarehouseEntityMapper warehouseEntityMapper;

    @Override
    public List<Warehouse> findAll() {
        List<WarehouseEntity> whEntitys = warehouseJpaRepository.findAllByDeletedAtIsNull();
        List<Warehouse> whDomains =warehouseEntityMapper.listEntityToDomain(whEntitys);
        return whDomains;
    }
}
