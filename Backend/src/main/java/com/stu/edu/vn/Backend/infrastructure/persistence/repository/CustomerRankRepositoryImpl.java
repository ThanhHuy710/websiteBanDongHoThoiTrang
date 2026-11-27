package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.CustomerRank;
import com.stu.edu.vn.Backend.domain.repository.CustomerRankRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CustomerRankEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.CustomerRankEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomerRankRepositoryImpl implements CustomerRankRepository {

    private final CustomerRankJpaRepository customerRankJpaRepository;
    private final CustomerRankEntityMapper customerRankEntityMapper;

    @Override
    public PageResult<CustomerRank> findAll(int page, int size) {
        Page<CustomerRankEntity> entityPage =
                customerRankJpaRepository.findAllByDeletedAtIsNull(PageRequest.of(page, size));
        return new PageResult<>(
                customerRankEntityMapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public List<CustomerRank> findAllOrderByMinSpendDesc() {
        return customerRankEntityMapper.listEntityToDomain(
                customerRankJpaRepository.findAllByDeletedAtIsNullOrderByMinSpendDesc()
        );
    }

    @Override
    public Optional<CustomerRank> findById(String id) {
        return customerRankJpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(customerRankEntityMapper::entityToDomain);
    }

    @Override
    public boolean existsByName(String name) {
        return customerRankJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public boolean existsByMinSpend(java.math.BigDecimal minSpend) {
        return customerRankJpaRepository.existsByMinSpendAndDeletedAtIsNull(minSpend);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, String id) {
        return customerRankJpaRepository.existsByNameAndIdNotAndDeletedAtIsNull(name, id);
    }

    @Override
    public boolean existsByMinSpendAndIdNot(java.math.BigDecimal minSpend, String id) {
        return customerRankJpaRepository.existsByMinSpendAndIdNotAndDeletedAtIsNull(minSpend, id);
    }

    @Override
    public CustomerRank save(CustomerRank customerRank) {
        CustomerRankEntity entity = customerRankEntityMapper.domainToEntity(customerRank);
        return customerRankEntityMapper.entityToDomain(customerRankJpaRepository.save(entity));
    }

    @Override
    public void softDeleteById(String id) {
        customerRankJpaRepository.softDeleteById(id);
    }
}
