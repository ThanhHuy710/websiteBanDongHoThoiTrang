package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Supplier;
import com.stu.edu.vn.Backend.domain.repository.SupplierRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.SupplierEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.SupplierEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class SupplierRepositoryImpl implements SupplierRepository {

    private final SupplierJpaRepository jpaRepository;
    private final SupplierEntityMapper mapper;

    @Override
    public PageResult<Supplier> findAll(int page, int size) {
        Page<SupplierEntity> entityPage = jpaRepository.findAllByDeletedAtIsNull(PageRequest.of(page, size));
        List<Supplier> domains = mapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(
                domains,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public PageResult<Supplier> searchSuppliers(String keyword, int page, int size) {
        Page<SupplierEntity> entityPage = jpaRepository.searchSuppliers(keyword, PageRequest.of(page, size));
        List<Supplier> domains = mapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(
                domains,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public Optional<Supplier> findById(String id) {
        Optional<SupplierEntity> optionalEntity = jpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Supplier> optionalDomain = optionalEntity.map(entity -> mapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Supplier save(Supplier supplier) {
        SupplierEntity entity = mapper.domainToEntity(supplier);
        entity = jpaRepository.save(entity);
        return mapper.entityToDomain(entity);
    }
}
