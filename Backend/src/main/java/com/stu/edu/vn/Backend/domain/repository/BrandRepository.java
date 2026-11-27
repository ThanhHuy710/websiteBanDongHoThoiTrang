package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Brand;

import java.util.Optional;

public interface BrandRepository {

    PageResult<Brand> findAll(int page, int size);

    PageResult<Brand> search(String name, int page, int size);

    Optional<Brand> findById(String id);

    boolean existsByName(String name);

    boolean existsBySlug(String slug);

    Brand save(Brand brand);

    void softDeleteById(String id);
}
