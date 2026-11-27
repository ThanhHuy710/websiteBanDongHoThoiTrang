package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.MovementType;

import java.util.Optional;

public interface MovementTypeRepository {

    PageResult<MovementType> findAll(int page, int size);

    PageResult<MovementType> search(String name, int page, int size);

    Optional<MovementType> findById(String id);

    boolean existsByName(String name);

    MovementType save(MovementType movementType);

    void softDeleteById(String id);
}
