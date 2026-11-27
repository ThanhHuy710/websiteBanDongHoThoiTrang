package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Category;

import java.util.Optional;

public interface CategoryRepository {

    PageResult<Category> findAll(int page, int size);

    Optional<Category> findById(String id);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, String id);

    boolean existsByParentId(String parentId);

    Category save(Category category);

    void softDeleteById(String id);
}
