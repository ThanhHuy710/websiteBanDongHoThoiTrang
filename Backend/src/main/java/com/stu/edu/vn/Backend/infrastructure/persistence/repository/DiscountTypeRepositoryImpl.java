package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.DiscountType;
import com.stu.edu.vn.Backend.domain.repository.DiscountTypeRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DiscountTypeEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DiscountTypeRepositoryImpl implements DiscountTypeRepository {

    private final DiscountTypeJpaRepository jpaRepository;

    @Override
    public List<DiscountType> findAllActive() {
        return jpaRepository.findByDeletedAtIsNull().stream()
                .map(this::entityToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<DiscountType> findById(String id) {
        Optional<DiscountTypeEntity> optionalEntity = jpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<DiscountType> optionalDomain = optionalEntity.map(entity -> this.entityToDomain(entity));
        return optionalDomain;
    }

    private DiscountType entityToDomain(DiscountTypeEntity entity) {
        if (entity == null) return null;
        return new DiscountType(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDeletedAt()
        );
    }
}
