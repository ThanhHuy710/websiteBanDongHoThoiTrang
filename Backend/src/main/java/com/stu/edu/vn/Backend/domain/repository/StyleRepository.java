package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Style;

import java.util.Optional;

public interface StyleRepository {

    PageResult<Style> findAll(int page, int size);
    PageResult<Style> search(String name, int page, int size);
    Optional<Style> findById(String id);
    boolean existsByName(String name);
    Style save(Style style);
    void softDeleteById(String id);
}
