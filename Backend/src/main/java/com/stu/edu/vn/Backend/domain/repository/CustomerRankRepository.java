package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.CustomerRank;

import java.util.List;
import java.util.Optional;

public interface CustomerRankRepository {

    PageResult<CustomerRank> findAll(int page, int size);

    List<CustomerRank> findAllOrderByMinSpendDesc();

    Optional<CustomerRank> findById(String id);

    boolean existsByName(String name);

    boolean existsByMinSpend(java.math.BigDecimal minSpend);

    boolean existsByNameAndIdNot(String name, String id);

    boolean existsByMinSpendAndIdNot(java.math.BigDecimal minSpend, String id);

    CustomerRank save(CustomerRank customerRank);

    void softDeleteById(String id);
}
