package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.ProductVariant;

import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository {

    List<ProductVariant> findAllByProductId(String productId);
    Optional<ProductVariant> findBySku(String sku);
    Optional<ProductVariant> findById(String id);
    List<ProductVariant> findAllByIdsWithLock(List<String> ids);
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, String id);
    ProductVariant save(ProductVariant variant);
    void softDeleteById(String id);
    void softDeleteAllByProductId(String productId);
}
