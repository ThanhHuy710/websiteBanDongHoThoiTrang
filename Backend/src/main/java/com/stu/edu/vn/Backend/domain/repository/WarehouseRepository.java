package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.Warehouse;

import java.util.List;

public interface WarehouseRepository {
    List<Warehouse> findAll();
}
