package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.MovementType;
import com.stu.edu.vn.Backend.domain.repository.MovementTypeRepository;

public class MovementTypeDomainService {

    private final MovementTypeRepository movementTypeRepository;

    public MovementTypeDomainService(MovementTypeRepository movementTypeRepository) {
        this.movementTypeRepository = movementTypeRepository;
    }

    public void validateForCreation(MovementType movementType) {
        checkNameUniqueness(movementType.getName());
    }

    public void validateForUpdate(MovementType existingMovementType, MovementType updatedMovementType) {
        boolean nameChanged = !existingMovementType.getName().equalsIgnoreCase(updatedMovementType.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedMovementType.getName());
        }
    }

    private void checkNameUniqueness(String name) {
        if (movementTypeRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.MOVEMENT_TYPE_NAME_DUPLICATED);
        }
    }
}
