package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.WatchType;

import java.util.Optional;

public interface WatchTypeRepository {

    PageResult<WatchType> findAll(int page, int size);
    PageResult<WatchType> search(String name, int page, int size);
    Optional<WatchType> findById(String id);
    boolean existsByName(String name);
    WatchType save(WatchType watchType);
    void softDeleteById(String id);
}
