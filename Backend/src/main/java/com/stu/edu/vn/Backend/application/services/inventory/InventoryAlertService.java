package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.LowStockAlert;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.interfaces.dto.inventory.LowStockAlertResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.InventoryAlertMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Tổng hợp các biến thể có tồn kho toàn hệ thống dưới ngưỡng cảnh báo.
@Service
@RequiredArgsConstructor
public class InventoryAlertService {

    private final InventorySerialRepository inventorySerialRepository;
    private final InventoryAlertMapper inventoryAlertMapper;

    @Transactional(readOnly = true)
    // Lấy danh sách cảnh báo tồn kho thấp theo phân trang.
    public PageResult<LowStockAlertResponse> getLowStockAlerts(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phân trang không hợp lệ.");
        }

        PageResult<LowStockAlert> result = inventorySerialRepository.findLowStockAlerts(page, size);
        List<LowStockAlertResponse> responses = result.getData().stream()
                .map(inventoryAlertMapper::domainToResponse)
                .toList();
        return new PageResult<>(responses, result.getCurrentPage(), result.getTotalPages(), result.getTotalElements());
    }
}
