package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.WatchType;
import com.stu.edu.vn.Backend.domain.repository.WatchTypeRepository;

public class WatchTypeDomainService {

    private final WatchTypeRepository watchTypeRepository;

    public WatchTypeDomainService(WatchTypeRepository watchTypeRepository) {
        this.watchTypeRepository = watchTypeRepository;
    }

    public void validateForCreation(WatchType watchType) {
        checkNameUniqueness(watchType.getName());
    }

    public void validateForUpdate(WatchType existingWatchType, WatchType updatedWatchType) {
        boolean nameChanged = !existingWatchType.getName().equalsIgnoreCase(updatedWatchType.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedWatchType.getName());
        }
    }

    private void checkNameUniqueness(String name) {
        if (watchTypeRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.WATCH_TYPE_NAME_DUPLICATED);
        }
    }
}
