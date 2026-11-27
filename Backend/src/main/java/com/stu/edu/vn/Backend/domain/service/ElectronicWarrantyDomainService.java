package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.domain.repository.ElectronicWarrantyRepository;

public class ElectronicWarrantyDomainService {

    private final ElectronicWarrantyRepository electronicWarrantyRepository;

    public ElectronicWarrantyDomainService(ElectronicWarrantyRepository electronicWarrantyRepository) {
        this.electronicWarrantyRepository = electronicWarrantyRepository;
    }

    public void validateForCreation(ElectronicWarranty warranty) {
        if (electronicWarrantyRepository.existsBySerialId(warranty.getSerialId())) {
            throw new BusinessException(ErrorCode.ELECTRONIC_WARRANTY_SERIAL_DUPLICATED);
        }
    }
}
