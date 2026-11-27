package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.GlassMaterial;
import com.stu.edu.vn.Backend.domain.repository.GlassMaterialRepository;

public class GlassMaterialDomainService {

    private final GlassMaterialRepository glassMaterialRepository;

    public GlassMaterialDomainService(GlassMaterialRepository glassMaterialRepository) {
        this.glassMaterialRepository = glassMaterialRepository;
    }

    public void validateForCreation(GlassMaterial glassMaterial) {
        checkNameUniqueness(glassMaterial.getName());
    }

    public void validateForUpdate(GlassMaterial existingGlassMaterial, GlassMaterial updatedGlassMaterial) {
        boolean nameChanged = !existingGlassMaterial.getName().equalsIgnoreCase(updatedGlassMaterial.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedGlassMaterial.getName());
        }
    }

    private void checkNameUniqueness(String name) {
        if (glassMaterialRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.GLASS_MATERIAL_NAME_DUPLICATED);
        }
    }
}
