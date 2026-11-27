package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.StrapMaterial;
import com.stu.edu.vn.Backend.domain.repository.StrapMaterialRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.StrapMaterialEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.StrapMaterialEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StrapMaterialRepositoryImpl implements StrapMaterialRepository {

    private final StrapMaterialJpaRepository strapMaterialJpaRepository;
    private final StrapMaterialEntityMapper strapMaterialEntityMapper;

    @Override
    public PageResult<StrapMaterial> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StrapMaterialEntity> entityPage = strapMaterialJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<StrapMaterial> data = strapMaterialEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<StrapMaterial> findById(String id) {
        Optional<StrapMaterialEntity> optionalEntity = strapMaterialJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<StrapMaterial> optionalDomain = optionalEntity.map(
                entity -> strapMaterialEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {

        return strapMaterialJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public StrapMaterial save(StrapMaterial strapMaterial) {
        StrapMaterialEntity entityToSave = strapMaterialEntityMapper.domainToEntity(strapMaterial);
        StrapMaterialEntity savedEntity = strapMaterialJpaRepository.save(entityToSave);
        return strapMaterialEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        strapMaterialJpaRepository.softDeleteById(id);
    }
}
