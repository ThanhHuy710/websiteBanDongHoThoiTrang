package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.domain.repository.ElectronicWarrantyRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ElectronicWarrantyEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.InventorySerialEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.ElectronicWarrantyEntityMapper;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Transactional(readOnly = true)
public class ElectronicWarrantyRepositoryImpl implements ElectronicWarrantyRepository {

    private final ElectronicWarrantyJpaRepository jpaRepository;
    private final ElectronicWarrantyEntityMapper entityMapper;
    private final EntityManager entityManager;

    public ElectronicWarrantyRepositoryImpl(ElectronicWarrantyJpaRepository jpaRepository,
                                            ElectronicWarrantyEntityMapper entityMapper,
                                            EntityManager entityManager) {
        this.jpaRepository = jpaRepository;
        this.entityMapper = entityMapper;
        this.entityManager = entityManager;
    }

    @Override
    public PageResult<ElectronicWarranty> findAll(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ElectronicWarrantyEntity> entityPage = jpaRepository.findAllBySearchAndDeletedAtIsNull(search, pageable);
        
        return new PageResult<>(
                entityMapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public PageResult<ElectronicWarranty> findByUserId(String userId, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ElectronicWarrantyEntity> entityPage = jpaRepository.findByBuyerUserIdAndSearch(userId, search, pageable);
        
        return new PageResult<>(
                entityMapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public Optional<ElectronicWarranty> findById(String id) {
        Optional<ElectronicWarrantyEntity> optionalEntity = jpaRepository.findByIdAndDeletedAtIsNull(id)
                .filter(entity -> entity.getDeletedAt() == null);
        Optional<ElectronicWarranty> optionalDomain = optionalEntity.map(entity -> entityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsBySerialId(String serialId) {
        return jpaRepository.existsBySerial_IdAndDeletedAtIsNull(serialId);
    }

    @Override
    @Transactional
    public ElectronicWarranty save(ElectronicWarranty warranty) {
        ElectronicWarrantyEntity entity = entityMapper.domainToEntity(warranty);

        ElectronicWarrantyEntity savedEntity = jpaRepository.save(entity);
        return entityMapper.entityToDomain(savedEntity);
    }

    @Override
    @Transactional
    public void softDeleteById(String id) {
        jpaRepository.softDeleteById(id);
    }
}
