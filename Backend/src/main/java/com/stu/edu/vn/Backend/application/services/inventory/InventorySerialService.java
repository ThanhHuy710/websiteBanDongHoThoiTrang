package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.interfaces.dto.inventory.InventorySerialResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.InventorySerialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Tra cứu toàn bộ serial vật lý theo chi nhánh, trạng thái và phân trang.
@Service
@RequiredArgsConstructor
public class InventorySerialService {

    private final InventorySerialRepository inventorySerialRepository;
    private final InventorySerialMapper inventorySerialMapper;

    @Transactional(readOnly = true)
    // Lọc serial kho hàng theo các điều kiện quản trị.
    public PageResult<InventorySerialResponse> getAllAdvanced(
            String branchId,
            InventorySerialStatus status,
            String sortDir,
            int page,
            int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phân trang không hợp lệ.");
        }
        String normalizedSort = sortDir == null ? "DESC" : sortDir.trim().toUpperCase();
        if (!("ASC".equals(normalizedSort) || "DESC".equals(normalizedSort))) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "sortDir chỉ nhận ASC hoặc DESC.");
        }
        String normalizedBranchId = branchId == null || branchId.isBlank() ? null : branchId.trim();
        PageResult<InventorySerial> result = inventorySerialRepository.findAllAdvanced(
                normalizedBranchId,
                status,
                normalizedSort,
                page,
                size
        );
        List<InventorySerialResponse> responses = result.getData().stream()
                .map(inventorySerialMapper::domainToResponse)
                .toList();
        return new PageResult<>(
                responses,
                result.getCurrentPage(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }
}
