package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.StrapMaterial;
import com.stu.edu.vn.Backend.domain.repository.StrapMaterialRepository;

public class StrapMaterialDomainService {

    private final StrapMaterialRepository strapMaterialRepository;

    public StrapMaterialDomainService(StrapMaterialRepository strapMaterialRepository) {
        this.strapMaterialRepository = strapMaterialRepository;
    }

    public void validateForCreation(StrapMaterial strapMaterial) {

        checkNameUniqueness(strapMaterial.getName());
    }

    public void validateForUpdate(StrapMaterial existingStrapMaterial, StrapMaterial updatedStrapMaterial) {
        boolean nameChanged = !existingStrapMaterial.getName().equalsIgnoreCase(updatedStrapMaterial.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedStrapMaterial.getName());
        }
    }

    private void checkNameUniqueness(String name) {
        if (strapMaterialRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.STRAP_MATERIAL_NAME_DUPLICATED);
        }
    }
}
