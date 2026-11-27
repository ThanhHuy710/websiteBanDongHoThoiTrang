package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.GlassMaterial;

import java.util.Optional;

public interface GlassMaterialRepository {

    PageResult<GlassMaterial> findAll(int page, int size);

    PageResult<GlassMaterial> search(String name, int page, int size);

    Optional<GlassMaterial> findById(String id);

    boolean existsByName(String name);

    GlassMaterial save(GlassMaterial glassMaterial);

    void softDeleteById(String id);
}
