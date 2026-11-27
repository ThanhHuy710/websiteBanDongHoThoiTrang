package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.DialShape;
import com.stu.edu.vn.Backend.domain.repository.DialShapeRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DialShapeEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.DialShapeEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DialShapeRepositoryImpl implements DialShapeRepository {

    private final DialShapeJpaRepository dialShapeJpaRepository;
    private final DialShapeEntityMapper dialShapeEntityMapper;

    @Override
    public PageResult<DialShape> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DialShapeEntity> entityPage = dialShapeJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<DialShape> data = dialShapeEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<DialShape> search(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DialShapeEntity> entityPage = dialShapeJpaRepository.searchByName(name, pageable);

        List<DialShape> data = dialShapeEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<DialShape> findById(String id) {
        Optional<DialShapeEntity> optionalEntity = dialShapeJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<DialShape> optionalDomain = optionalEntity.map(entity -> dialShapeEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {
        return dialShapeJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public DialShape save(DialShape dialShape) {
        DialShapeEntity entityToSave = dialShapeEntityMapper.domainToEntity(dialShape);
        DialShapeEntity savedEntity = dialShapeJpaRepository.save(entityToSave);
        return dialShapeEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        dialShapeJpaRepository.softDeleteById(id);
    }
}
