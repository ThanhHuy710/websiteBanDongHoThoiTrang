package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.DiscountType;
import java.util.List;
import java.util.Optional;

public interface DiscountTypeRepository {
    List<DiscountType> findAllActive();
    Optional<DiscountType> findById(String id);
}
