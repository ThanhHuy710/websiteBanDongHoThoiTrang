package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.inventory.InventoryAlertService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.inventory.LowStockAlertResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/inventory/alerts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Inventory Alerts", description = "Cảnh báo tồn kho toàn hệ thống")
public class InventoryAlertController {

    private final InventoryAlertService inventoryAlertService;

    @GetMapping("/low-stock")
    @Operation(summary = "Lấy danh sách biến thể có tổng serial bán được thấp hơn ngưỡng")
    public ResponseEntity<ApiResponse<PageResult<LowStockAlertResponse>>> getLowStockAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy cảnh báo tồn kho thành công.",
                inventoryAlertService.getLowStockAlerts(page, size)));
    }
}
