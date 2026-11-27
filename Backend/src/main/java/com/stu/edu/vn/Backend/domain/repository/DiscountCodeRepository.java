package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.DiscountCode;

import java.util.Optional;

public interface DiscountCodeRepository {
    DiscountCode save(DiscountCode discountCode);
    Optional<DiscountCode> findById(String id);
    Optional<DiscountCode> findByCodeAndDeletedAtIsNull(String code);
    PageResult<DiscountCode> findAll(int page, int size);
    PageResult<DiscountCode> advancedSearch(String keyword, String typeId, String status, String sortBy, String sortDirection, int page, int size);
    void softDeleteById(String id);
}
