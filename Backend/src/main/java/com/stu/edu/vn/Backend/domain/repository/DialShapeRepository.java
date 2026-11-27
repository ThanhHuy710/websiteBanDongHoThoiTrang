package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.DialShape;

import java.util.Optional;

public interface DialShapeRepository {

    PageResult<DialShape> findAll(int page, int size);

    PageResult<DialShape> search(String name, int page, int size);

    Optional<DialShape> findById(String id);

    boolean existsByName(String name);

    DialShape save(DialShape dialShape);

    void softDeleteById(String id);
}
