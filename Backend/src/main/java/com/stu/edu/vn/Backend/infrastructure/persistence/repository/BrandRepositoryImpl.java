package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Brand;
import com.stu.edu.vn.Backend.domain.repository.BrandRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BrandEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.BrandEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BrandRepositoryImpl implements BrandRepository {

    private final BrandJpaRepository brandJpaRepository;
    private final BrandEntityMapper brandEntityMapper;

    @Override
    public PageResult<Brand> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BrandEntity> entityPage = brandJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<Brand> data = brandEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<Brand> search(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BrandEntity> entityPage = brandJpaRepository.searchByName(name, pageable);

        List<Brand> data = brandEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<Brand> findById(String id) {
        Optional<BrandEntity> optionalEntity = brandJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Brand> optionalDomain = optionalEntity.map(
                entity -> brandEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {
        return brandJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return brandJpaRepository.existsBySlugAndDeletedAtIsNull(slug);
    }

    @Override
    public Brand save(Brand brand) {
        BrandEntity entityToSave = brandEntityMapper.domainToEntity(brand);
        
        BrandEntity savedEntity = brandJpaRepository.save(entityToSave);
        return brandEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        brandJpaRepository.softDeleteById(id);
    }
}
