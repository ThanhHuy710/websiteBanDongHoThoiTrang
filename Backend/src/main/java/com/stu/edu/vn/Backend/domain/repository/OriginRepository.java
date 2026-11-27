package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Origin;

import java.util.Optional;

public interface OriginRepository {

    PageResult<Origin> findAll(int page, int size);
    Optional<Origin> findById(String id);
    boolean existsByCountryName(String countryName);
    default boolean existsByName(String name) {
        return existsByCountryName(name);
    }
    Origin save(Origin origin);
    void softDeleteById(String id);
}
