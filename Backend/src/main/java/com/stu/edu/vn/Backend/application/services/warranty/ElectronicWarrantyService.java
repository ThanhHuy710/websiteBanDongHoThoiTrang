package com.stu.edu.vn.Backend.application.services.warranty;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.repository.ElectronicWarrantyRepository;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.domain.service.ElectronicWarrantyDomainService;
import com.stu.edu.vn.Backend.domain.service.WarrantyClaimPolicy;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.CreateElectronicWarrantyRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.ElectronicWarrantyResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.WarrantyClaimEligibilityResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.UpdateElectronicWarrantyRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.ElectronicWarrantyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

// Quản lý thẻ bảo hành điện tử gắn với người mua và serial vật lý.
@Service
@RequiredArgsConstructor
public class ElectronicWarrantyService {

    private final ElectronicWarrantyRepository warrantyRepository;
    private final UserRepository userRepository;
    private final InventorySerialRepository serialRepository;
    private final ElectronicWarrantyDomainService warrantyDomainService;
    private final ElectronicWarrantyMapper warrantyMapper;
    private final WarrantyClaimPolicy warrantyClaimPolicy;

    @Transactional(readOnly = true)
    // Lấy toàn bộ bảo hành điện tử theo tìm kiếm và phân trang.
    public PageResult<ElectronicWarrantyResponse> getAllWarranties(String search, int page, int size) {
        PageResult<ElectronicWarranty> pageResult = warrantyRepository.findAll(search, page, size);

        List<ElectronicWarrantyResponse> responseList = pageResult.getData().stream()
                .map(this::enrichWarrantyResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    // Lấy danh sách bảo hành điện tử thuộc một khách hàng.
    public PageResult<ElectronicWarrantyResponse> getWarrantiesByUserId(String userId, String search, int page, int size) {
        // Có thể kiểm tra user tồn tại không
        userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));

        PageResult<ElectronicWarranty> pageResult = warrantyRepository.findByUserId(userId, search, page, size);

        List<ElectronicWarrantyResponse> responseList = pageResult.getData().stream()
                .map(this::enrichWarrantyResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    // Lấy chi tiết thẻ bảo hành theo mã.
    public ElectronicWarrantyResponse getWarrantyById(String id) {
        ElectronicWarranty warranty = findWarrantyOrThrow(id);
        return enrichWarrantyResponse(warranty);
    }

    @Transactional
    // Tạo thẻ bảo hành sau khi xác minh người dùng và serial.
    public ElectronicWarrantyResponse createWarranty(CreateElectronicWarrantyRequest request) {
        ElectronicWarranty warranty = warrantyMapper.requestToDomain(request);
        warranty.setId(UUID.randomUUID().toString());

        validateForeignKeys(warranty.getBuyerUserId(), warranty.getSerialId());
        warrantyDomainService.validateForCreation(warranty);

        ElectronicWarranty savedWarranty = warrantyRepository.save(warranty);
        return enrichWarrantyResponse(savedWarranty);
    }

    @Transactional
    // Cập nhật thông tin và quan hệ của thẻ bảo hành.
    public ElectronicWarrantyResponse updateWarranty(String id, UpdateElectronicWarrantyRequest request) {
        ElectronicWarranty existingWarranty = findWarrantyOrThrow(id);

        validateForeignKeys(request.getBuyerUserId(), request.getSerialId());
        
        if (!existingWarranty.getSerialId().equals(request.getSerialId())) {
             ElectronicWarranty tempForValidation = new ElectronicWarranty();
             tempForValidation.setSerialId(request.getSerialId());
             warrantyDomainService.validateForCreation(tempForValidation);
        }

        warrantyMapper.updateDomainFromRequest(request, existingWarranty);
        ElectronicWarranty savedWarranty = warrantyRepository.save(existingWarranty);
        return enrichWarrantyResponse(savedWarranty);
    }

    @Transactional
    // Xóa mềm thẻ bảo hành điện tử.
    public void deleteWarranty(String id) {
        findWarrantyOrThrow(id);
        warrantyRepository.softDeleteById(id);
    }

    // Tìm thẻ bảo hành hoặc báo lỗi không tồn tại.
    private ElectronicWarranty findWarrantyOrThrow(String id) {
        return warrantyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ELECTRONIC_WARRANTY_NOT_FOUND));
    }

    // Kiểm tra người mua và serial tham chiếu đều tồn tại.
    private void validateForeignKeys(String userId, String serialId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
        serialRepository.findById(serialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_SERIAL_NOT_FOUND));
    }

    // Map và bổ sung dữ liệu người mua, serial cho response.
    private ElectronicWarrantyResponse enrichWarrantyResponse(ElectronicWarranty warranty) {
        ElectronicWarrantyResponse response = warrantyMapper.domainToResponse(warranty);
        response.setClaimEligibilities(warrantyClaimPolicy.getEligibilities(warranty, LocalDate.now())
                .stream()
                .map(item -> new WarrantyClaimEligibilityResponse(
                        item.claimType(),
                        item.available(),
                        item.complimentary(),
                        item.message()
                ))
                .toList());
        return response;
    }
}
