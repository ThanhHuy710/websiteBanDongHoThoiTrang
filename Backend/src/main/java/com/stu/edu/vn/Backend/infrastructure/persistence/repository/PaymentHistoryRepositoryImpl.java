package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.PaymentHistory;
import com.stu.edu.vn.Backend.domain.repository.PaymentHistoryRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.PaymentHistoryEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.PaymentHistoryEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PaymentHistoryRepositoryImpl implements PaymentHistoryRepository {
    private final PaymentHistoryJpaRepository jpaRepository;
    private final PaymentHistoryEntityMapper mapper;
        private final PaymentMethodJpaRepository paymentMethodJpaRepository;

    @Override
    public PaymentHistory save(PaymentHistory paymentHistory) {
        PaymentHistoryEntity entity = mapper.domainToEntity(paymentHistory);
        PaymentHistoryEntity saved = jpaRepository.save(entity);
        return mapper.entityToDomain(saved);
    }
}
