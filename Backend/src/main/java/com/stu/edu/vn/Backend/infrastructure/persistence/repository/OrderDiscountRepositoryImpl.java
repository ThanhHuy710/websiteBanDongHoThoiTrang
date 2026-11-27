package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.OrderDiscount;
import com.stu.edu.vn.Backend.domain.repository.OrderDiscountRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderDiscountEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.OrderDiscountEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrderDiscountRepositoryImpl implements OrderDiscountRepository {

    private final OrderDiscountJpaRepository jpaRepository;
    private final OrderDiscountEntityMapper mapper;
    private final OrderJpaRepository orderJpaRepository;

    @Override
    public OrderDiscount save(OrderDiscount orderDiscount) {
        OrderDiscountEntity entity = mapper.domainToEntity(orderDiscount);
        OrderDiscountEntity savedEntity = jpaRepository.save(entity);
        return mapper.entityToDomain(savedEntity);
    }
}
