package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;

public class ProductDomainService {


    private final ProductRepository productRepository;


    public ProductDomainService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    public void validateForCreation(Product product) {
        checkNameNotDuplicated(product.getName());
    }

    public void validateForUpdate(Product existing, Product updated) {
        if (!existing.getName().equals(updated.getName())) {
            checkNameNotDuplicated(updated.getName());
        }
    }


    private void checkNameNotDuplicated(String name) {
        if (productRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.PRODUCT_NAME_DUPLICATED);
        }
    }
}
