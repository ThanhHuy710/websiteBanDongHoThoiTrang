package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;

import java.util.Optional;

public interface ElectronicWarrantyRepository {

    PageResult<ElectronicWarranty> findAll(String search, int page, int size);

    PageResult<ElectronicWarranty> findByUserId(String userId, String search, int page, int size);

    Optional<ElectronicWarranty> findById(String id);

    boolean existsBySerialId(String serialId);

    ElectronicWarranty save(ElectronicWarranty warranty);

    void softDeleteById(String id);
}
