package com.stu.edu.vn.Backend.domain.repository;

import java.util.List;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Product;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductRepository {

    PageResult<Product> findAll(int page, int size);
    List<Product> findTopSellingWatches(String watchTypeId, int limit);
    PageResult<Product> searchAdvanced(String keyword, List<String> categoryIds, List<String> brandIds, List<String> watchTypeIds, List<String> movementTypeIds, List<String> styleIds, List<String> glassMaterialIds, List<String> dialShapeIds, String strapMaterialId, BigDecimal minPrice, BigDecimal maxPrice, int page, int size);
    Optional<Product> findById(String id);
    boolean existsByName(String name);
    boolean existsByCategoryId(String categoryId);
    Product save(Product product);
    void softDeleteById(String id);
}
