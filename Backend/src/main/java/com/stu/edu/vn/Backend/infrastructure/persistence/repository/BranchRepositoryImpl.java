package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;

import java.util.Collections;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BranchEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.BranchEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BranchRepositoryImpl implements BranchRepository {

    private final BranchJpaRepository branchJpaRepository;
    private final BranchEntityMapper branchEntityMapper;

    @Override
    public Optional<Branch> findById(String id) {
        Optional<BranchEntity> optionalEntity = branchJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Branch> optionalDomain = optionalEntity.
                map(entity -> branchEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Optional<Branch> findByWarehouseId(String warehouseId) {
        return branchJpaRepository.findByWarehouse_IdAndDeletedAtIsNull(warehouseId)
                .map(branchEntityMapper::entityToDomain);
    }

    @Override
    public boolean existsById(String id) {
        return branchJpaRepository.existsByIdAndDeletedAtIsNull(id);
    }

    @Override
    public PageResult<Branch> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BranchEntity> entityPage = branchJpaRepository.findAllByDeletedAtIsNull(pageable);
        
        List<Branch> data = branchEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }


    @Override
    public List<Branch> findTop3NearestBranches(Double customerLat, Double customerLng) {
        List<BranchEntity> entities = branchJpaRepository.findTop3NearestBranches(customerLat, customerLng);
        return entities.stream().map(branchEntityMapper::entityToDomain).toList();
    }

    @Override
    public List<Branch> findByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return branchJpaRepository.findByIdInAndDeletedAtIsNull(ids).stream()
                .map(branchEntityMapper::entityToDomain).toList();
    }
}
