package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.PaymentMethod;
import com.stu.edu.vn.Backend.domain.repository.PaymentMethodRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.PaymentMethodEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.PaymentMethodEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PaymentMethodRepositoryImpl implements PaymentMethodRepository {

    private final PaymentMethodJpaRepository paymentMethodJpaRepository;
    private final PaymentMethodEntityMapper paymentMethodEntityMapper;

    @Override
    public Optional<PaymentMethod> findById(String id) {
        Optional<PaymentMethodEntity> optionalEntity = paymentMethodJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<PaymentMethod> optionalDomain = optionalEntity.map(
                entity -> paymentMethodEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsById(String id) {
        return paymentMethodJpaRepository.existsByIdAndDeletedAtIsNull(id);
    }
}
