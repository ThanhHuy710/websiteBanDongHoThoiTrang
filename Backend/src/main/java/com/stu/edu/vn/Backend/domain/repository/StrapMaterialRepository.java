package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.StrapMaterial;

import java.util.Optional;

public interface StrapMaterialRepository {

    PageResult<StrapMaterial> findAll(int page, int size);
    Optional<StrapMaterial> findById(String id);
    boolean existsByName(String name);
    StrapMaterial save(StrapMaterial strapMaterial);
    void softDeleteById(String id);
}
