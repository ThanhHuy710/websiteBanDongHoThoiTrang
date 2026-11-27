package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.inventory.WarehouseService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.WarehouseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.InventoryItemResponse;

import java.util.List;

@Tag(name = "Warehouses", description = "Quản lý kho hàng (Warehouse)")
@RestController
@RequestMapping("/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @Operation(summary = "Lấy danh sách kho nhận")
    @GetMapping
    public ResponseEntity<ApiResponse<List<WarehouseResponse>>> getAllWarehouses() {
        List<WarehouseResponse> response = warehouseService.getAllWarehouses();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách kho hàng thành công", response));
    }
    @Operation(summary = "Lấy danh sách tồn kho theo chi nhánh (có phân trang)")
    @GetMapping("/{id}/inventory")
    public ResponseEntity<ApiResponse<PageResult<InventoryItemResponse>>> getInventory(
            @PathVariable("id") String warehouseId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<InventoryItemResponse> result = warehouseService.getInventoryByWarehouse(warehouseId, keyword, page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách tồn kho thành công", result));
    }
}
