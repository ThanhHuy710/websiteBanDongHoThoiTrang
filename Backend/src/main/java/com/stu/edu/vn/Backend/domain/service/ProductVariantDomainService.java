package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProductVariantDomainService {


    private final ProductVariantRepository productVariantRepository;


    public ProductVariantDomainService(ProductVariantRepository productVariantRepository) {
        this.productVariantRepository = productVariantRepository;
    }


    public void validateSkuListNoDuplicate(List<String> skus) {

        checkSkuListNoDuplicate(skus);
    }

    public void validateSkuUniquenessForCreation(String sku) {

        checkSkuNotExistsInDb(sku);
    }

    public void validateSkuUniquenessForUpdate(String sku, String variantId) {
        if (productVariantRepository.existsBySkuAndIdNot(sku, variantId)) {
            throw new BusinessException(ErrorCode.PRODUCT_VARIANT_SKU_DUPLICATED);
        }
    }


    private void checkSkuListNoDuplicate(List<String> skus) {
        Set<String> seen = new HashSet<>();
        for (String sku : skus) {
            if (!seen.add(sku)) {
                throw new BusinessException(ErrorCode.PRODUCT_VARIANT_SKU_DUPLICATED_IN_REQUEST);
            }
        }
    }

    private void checkSkuNotExistsInDb(String sku) {
        if (productVariantRepository.existsBySku(sku)) {
            throw new BusinessException(ErrorCode.PRODUCT_VARIANT_SKU_DUPLICATED);
        }
    }
}
