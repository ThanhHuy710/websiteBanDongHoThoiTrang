package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import java.util.List;

import com.stu.edu.vn.Backend.domain.model.Branch;

import java.util.Optional;

public interface BranchRepository {

    Optional<Branch> findById(String id);

    Optional<Branch> findByWarehouseId(String warehouseId);

    boolean existsById(String id);

    PageResult<Branch> findAll(int page, int size);


    List<Branch> findTop3NearestBranches(Double customerLat, Double customerLng);

    List<Branch> findByIds(List<String> ids);
}
