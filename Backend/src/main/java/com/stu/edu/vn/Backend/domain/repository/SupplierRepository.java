package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Supplier;

import java.util.Optional;

public interface SupplierRepository {

    PageResult<Supplier> findAll(int page, int size);
    PageResult<Supplier> searchSuppliers(String keyword, int page, int size);
    Optional<Supplier> findById(String id);
    Supplier save(Supplier supplier);
}
