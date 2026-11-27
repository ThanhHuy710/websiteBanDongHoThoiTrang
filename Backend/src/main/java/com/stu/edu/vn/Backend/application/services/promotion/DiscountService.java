package com.stu.edu.vn.Backend.application.services.promotion;

import com.stu.edu.vn.Backend.domain.model.DiscountType;
import com.stu.edu.vn.Backend.domain.repository.DiscountTypeRepository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.DiscountCode;
import com.stu.edu.vn.Backend.domain.repository.DiscountCodeRepository;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeUpdateRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.DiscountCodeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

// Quản lý vòng đời mã giảm giá và điều kiện áp dụng.
@Service
@RequiredArgsConstructor
public class DiscountService {

    private final DiscountCodeRepository discountCodeRepository;
    private final DiscountCodeMapper discountCodeMapper;
    private final DiscountTypeRepository discountTypeRepository;

    @Transactional
    // Tạo mã giảm giá sau khi xác minh loại và mã không trùng.
    public DiscountCodeResponse createDiscountCode(DiscountCodeCreateRequest request) {

        discountCodeRepository.findByCodeAndDeletedAtIsNull(request.getCode())
                .ifPresent(discount -> {
                    throw new BusinessException(ErrorCode.DISCOUNT_CODE_DUPLICATED);
                });

        DiscountCode discountCode = discountCodeMapper.requestToDomain(request);
        
        com.stu.edu.vn.Backend.domain.model.DiscountType discountType = discountTypeRepository.findById(request.getTypeId())
                .orElseThrow(() -> new BusinessException(ErrorCode  .DISCOUNT_TYPE_NOT_FOUND));
        discountCode.setType(discountType);
        
        discountCode.validate();
        discountCode.setId(UUID.randomUUID().toString());

        DiscountCode saved = discountCodeRepository.save(discountCode);
        return discountCodeMapper.domainToResponse(saved);
    }

    @Transactional
    // Cập nhật mã giảm giá và giữ nguyên các quan hệ cần thiết.
    public DiscountCodeResponse updateDiscountCode(String id, DiscountCodeUpdateRequest request) {
        DiscountCode discountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DISCOUNT_NOT_FOUND));

        // Check if code is changed and duplicated
        if (!discountCode.getCode().equals(request.getCode())) {
            discountCodeRepository.findByCodeAndDeletedAtIsNull(request.getCode())
                    .ifPresent(discount -> {
                        throw new BusinessException(ErrorCode.DISCOUNT_CODE_DUPLICATED);
                    });
        }

        discountCodeMapper.updateDomainFromRequest(request, discountCode);
        
        DiscountType discountType = discountTypeRepository.findById(request.getTypeId())
                .orElseThrow(() -> new BusinessException(ErrorCode.DISCOUNT_TYPE_NOT_FOUND));
        discountCode.setType(discountType);
        
        discountCode.validate();
        DiscountCode saved = discountCodeRepository.save(discountCode);
        return discountCodeMapper.domainToResponse(saved);
    }

    @Transactional(readOnly = true)
    // Lấy danh sách mã giảm giá theo phân trang.
    public PageResult<DiscountCodeResponse> getAllDiscountCodes(int page, int size) {
        PageResult<DiscountCode> result = discountCodeRepository.findAll(page, size);
        return new PageResult<>(
                result.getData().stream().map(discountCodeMapper::domainToResponse).toList(),
                result.getCurrentPage(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    // Tìm mã giảm giá theo từ khóa, loại, trạng thái và sắp xếp.
    public PageResult<DiscountCodeResponse> advancedSearch(String keyword, String typeId, String status, String sortBy, String sortDirection, int page, int size) {
        PageResult<DiscountCode> result = discountCodeRepository.advancedSearch(keyword, typeId, status, sortBy, sortDirection, page, size);
        return new PageResult<>(
                result.getData().stream().map(discountCodeMapper::domainToResponse).toList(),
                result.getCurrentPage(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    @Transactional
    // Xóa mềm mã giảm giá theo mã định danh.
    public void deleteDiscountCode(String id) {
        DiscountCode discountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DISCOUNT_NOT_FOUND));
        discountCodeRepository.softDeleteById(discountCode.getId());
    }
    @Transactional(readOnly = true)
    // Tra cứu mã giảm giá đang hoạt động theo code.
    public DiscountCodeResponse getDiscountByCode(String code) {
        DiscountCode discountCode = discountCodeRepository.findByCodeAndDeletedAtIsNull(code)
                .orElseThrow(() -> new BusinessException(ErrorCode.DISCOUNT_NOT_FOUND));
        discountCode.validateForBasicUse(java.time.LocalDate.now());
        return discountCodeMapper.domainToResponse(discountCode);
    }
}
