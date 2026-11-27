package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Style;
import com.stu.edu.vn.Backend.domain.repository.StyleRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.StyleEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.StyleEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StyleRepositoryImpl implements StyleRepository {

    private final StyleJpaRepository styleJpaRepository;
    private final StyleEntityMapper styleEntityMapper;

    @Override
    public PageResult<Style> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StyleEntity> entityPage = styleJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<Style> data = styleEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<Style> search(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StyleEntity> entityPage = styleJpaRepository.searchByName(name, pageable);

        List<Style> data = styleEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<Style> findById(String id) {
        Optional<StyleEntity> optionalEntity = styleJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Style> optionalDomain = optionalEntity.map(entity -> styleEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {
        return styleJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public Style save(Style style) {
        StyleEntity entityToSave = styleEntityMapper.domainToEntity(style);
        StyleEntity savedEntity = styleJpaRepository.save(entityToSave);
        return styleEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        styleJpaRepository.softDeleteById(id);
    }
}
