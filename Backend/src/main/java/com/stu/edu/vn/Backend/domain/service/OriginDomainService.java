package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Origin;
import com.stu.edu.vn.Backend.domain.repository.OriginRepository;

public class OriginDomainService {


    private final OriginRepository originRepository;


    public OriginDomainService(OriginRepository originRepository) {
        this.originRepository = originRepository;
    }

    public void validateForCreation(Origin origin) {
        checkCountryNameUniqueness(origin.getCountryName());
    }

    public void validateForUpdate(Origin existingOrigin, Origin updatedOrigin) {
        boolean tenQuocGiaThayDoi = !existingOrigin.getCountryName()
                .equalsIgnoreCase(updatedOrigin.getCountryName());

        if (tenQuocGiaThayDoi) {
            checkCountryNameUniqueness(updatedOrigin.getCountryName());
        }
    }

    private void checkCountryNameUniqueness(String countryName) {
        if (originRepository.existsByCountryName(countryName)) {
            throw new BusinessException(ErrorCode.ORIGIN_NAME_DUPLICATED);
        }
    }
}
