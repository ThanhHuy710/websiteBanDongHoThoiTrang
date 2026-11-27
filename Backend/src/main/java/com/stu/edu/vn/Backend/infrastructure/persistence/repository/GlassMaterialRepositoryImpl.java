package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.GlassMaterial;
import com.stu.edu.vn.Backend.domain.repository.GlassMaterialRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.GlassMaterialEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.GlassMaterialEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class GlassMaterialRepositoryImpl implements GlassMaterialRepository {

    private final GlassMaterialJpaRepository glassMaterialJpaRepository;
    private final GlassMaterialEntityMapper glassMaterialEntityMapper;

    @Override
    public PageResult<GlassMaterial> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GlassMaterialEntity> entityPage = glassMaterialJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<GlassMaterial> data = glassMaterialEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<GlassMaterial> search(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GlassMaterialEntity> entityPage = glassMaterialJpaRepository.searchByName(name, pageable);

        List<GlassMaterial> data = glassMaterialEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<GlassMaterial> findById(String id) {
        Optional<GlassMaterialEntity> optionalEntity = glassMaterialJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<GlassMaterial> optionalDomain = optionalEntity.map(
                entity -> glassMaterialEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {
        return glassMaterialJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public GlassMaterial save(GlassMaterial glassMaterial) {
        GlassMaterialEntity entityToSave = glassMaterialEntityMapper.domainToEntity(glassMaterial);
        GlassMaterialEntity savedEntity = glassMaterialJpaRepository.save(entityToSave);
        return glassMaterialEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        glassMaterialJpaRepository.softDeleteById(id);
    }
}
