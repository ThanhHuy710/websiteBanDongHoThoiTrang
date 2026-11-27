package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.DialShape;
import com.stu.edu.vn.Backend.domain.repository.DialShapeRepository;

public class DialShapeDomainService {

    private final DialShapeRepository dialShapeRepository;

    public DialShapeDomainService(DialShapeRepository dialShapeRepository) {
        this.dialShapeRepository = dialShapeRepository;
    }

    public void validateForCreation(DialShape dialShape) {
        checkNameUniqueness(dialShape.getName());
    }

    public void validateForUpdate(DialShape existingDialShape, DialShape updatedDialShape) {
        boolean nameChanged = !existingDialShape.getName().equalsIgnoreCase(updatedDialShape.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedDialShape.getName());
        }
    }

    private void checkNameUniqueness(String name) {
        if (dialShapeRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.DIAL_SHAPE_NAME_DUPLICATED);
        }
    }
}
