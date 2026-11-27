package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.MovementType;
import com.stu.edu.vn.Backend.domain.repository.MovementTypeRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.MovementTypeEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.MovementTypeEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MovementTypeRepositoryImpl implements MovementTypeRepository {

    private final MovementTypeJpaRepository movementTypeJpaRepository;
    private final MovementTypeEntityMapper movementTypeEntityMapper;

    @Override
    public PageResult<MovementType> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MovementTypeEntity> entityPage = movementTypeJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<MovementType> data = movementTypeEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<MovementType> search(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MovementTypeEntity> entityPage = movementTypeJpaRepository.searchByName(name, pageable);

        List<MovementType> data = movementTypeEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<MovementType> findById(String id) {
        Optional<MovementTypeEntity> optionalEntity = movementTypeJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<MovementType> optionalDomain = optionalEntity.map(entity -> movementTypeEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {
        return movementTypeJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public MovementType save(MovementType movementType) {
        MovementTypeEntity entityToSave = movementTypeEntityMapper.domainToEntity(movementType);
        MovementTypeEntity savedEntity = movementTypeJpaRepository.save(entityToSave);
        return movementTypeEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        movementTypeJpaRepository.softDeleteById(id);
    }
}
