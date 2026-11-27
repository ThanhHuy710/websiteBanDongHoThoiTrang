package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Brand;
import com.stu.edu.vn.Backend.domain.repository.BrandRepository;

public class BrandDomainService {

    private final BrandRepository brandRepository;

    public BrandDomainService(BrandRepository brandRepository) {

        this.brandRepository = brandRepository;
    }

    public void validateForCreation(Brand brand) {
        checkNameUniqueness(brand.getName());
        checkSlugUniqueness(brand.getSlug());
    }

    public void validateForUpdate(Brand existingBrand, Brand updatedBrand) {
        boolean nameChanged = !existingBrand.getName().equalsIgnoreCase(updatedBrand.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedBrand.getName());
        }

        boolean slugChanged = !existingBrand.getSlug().equalsIgnoreCase(updatedBrand.getSlug());
        if (slugChanged) {
            checkSlugUniqueness(updatedBrand.getSlug());
        }
    }

    private void checkNameUniqueness(String name) {
        if (brandRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.BRAND_NAME_DUPLICATED);
        }
    }

    private void checkSlugUniqueness(String slug) {
        if (brandRepository.existsBySlug(slug)) {
            throw new BusinessException(ErrorCode.BRAND_SLUG_DUPLICATED);
        }
    }
}
