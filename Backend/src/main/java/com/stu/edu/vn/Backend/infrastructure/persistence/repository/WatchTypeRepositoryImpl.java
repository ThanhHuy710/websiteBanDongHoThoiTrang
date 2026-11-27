package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.WatchType;
import com.stu.edu.vn.Backend.domain.repository.WatchTypeRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WatchTypeEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.WatchTypeEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class WatchTypeRepositoryImpl implements WatchTypeRepository {

    private final WatchTypeJpaRepository watchTypeJpaRepository;
    private final WatchTypeEntityMapper watchTypeEntityMapper;

    @Override
    public PageResult<WatchType> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WatchTypeEntity> entityPage = watchTypeJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<WatchType> data = watchTypeEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<WatchType> search(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WatchTypeEntity> entityPage = watchTypeJpaRepository.searchByName(name, pageable);

        List<WatchType> data = watchTypeEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<WatchType> findById(String id) {
        Optional<WatchTypeEntity> optionalEntity = watchTypeJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<WatchType> optionalDomain = optionalEntity.map(
                entity -> watchTypeEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {
        return watchTypeJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public WatchType save(WatchType watchType) {
        WatchTypeEntity entityToSave = watchTypeEntityMapper.domainToEntity(watchType);
        WatchTypeEntity savedEntity = watchTypeJpaRepository.save(entityToSave);
        return watchTypeEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        watchTypeJpaRepository.softDeleteById(id);
    }
}
