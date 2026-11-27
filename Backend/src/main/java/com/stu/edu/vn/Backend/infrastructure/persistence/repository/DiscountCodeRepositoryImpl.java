package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.DiscountCode;
import com.stu.edu.vn.Backend.domain.repository.DiscountCodeRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DiscountCodeEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.DiscountCodeEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DiscountCodeRepositoryImpl implements DiscountCodeRepository {

    private final DiscountCodeJpaRepository jpaRepository;
    private final DiscountCodeEntityMapper mapper;

    @Override
    public DiscountCode save(DiscountCode discountCode) {
        DiscountCodeEntity entity = mapper.domainToEntity(discountCode);
        DiscountCodeEntity savedEntity = jpaRepository.save(entity);
        return mapper.entityToDomain(savedEntity);
    }

    @Override
    public Optional<DiscountCode> findById(String id) {
        Optional<DiscountCodeEntity> optionalEntity = jpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<DiscountCode> optionalDomain = optionalEntity.map(entity -> mapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Optional<DiscountCode> findByCodeAndDeletedAtIsNull(String code) {
        Optional<DiscountCodeEntity> optionalEntity = jpaRepository.findByCodeAndDeletedAtIsNull(code);
        Optional<DiscountCode> optionalDomain = optionalEntity.map(
                entity -> mapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public PageResult<DiscountCode> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DiscountCodeEntity> entityPage = jpaRepository.findAllByDeletedAtIsNull(pageable);
        List<DiscountCode> data = mapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<DiscountCode> advancedSearch(String keyword, String typeId, String status, String sortBy, String sortDirection, int page, int size) {
        String sortProperty = (sortBy != null && !sortBy.isEmpty()) ? sortBy : "startDate";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortProperty));

        Page<DiscountCodeEntity> entityPage = jpaRepository.searchDiscountsAdvanced(
                (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null,
                (typeId != null && !typeId.trim().isEmpty()) ? typeId.trim() : null,
                (status != null && !status.trim().isEmpty()) ? status.trim() : null,
                pageable
        );

        List<DiscountCode> data = mapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public void softDeleteById(String id) {
        jpaRepository.softDeleteById(id);
    }
}
