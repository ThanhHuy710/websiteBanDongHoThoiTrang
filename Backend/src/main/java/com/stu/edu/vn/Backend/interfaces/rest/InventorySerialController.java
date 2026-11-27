package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.inventory.InventorySerialService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.inventory.InventorySerialResponse;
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
@RequestMapping("/v1/inventory-serials")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
@Tag(name = "Inventory Serials", description = "Tra cứu kho hàng theo từng serial vật lý")
public class InventorySerialController {

    private final InventorySerialService inventorySerialService;

    @GetMapping
    @Operation(summary = "Lọc nâng cao toàn bộ serial trong hệ thống")
    public ResponseEntity<ApiResponse<PageResult<InventorySerialResponse>>> getAll(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) InventorySerialStatus status,
            @RequestParam(defaultValue = "DESC") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<InventorySerialResponse> result = inventorySerialService.getAllAdvanced(
                branchId,
                status,
                sortDir,
                page,
                size
        );
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách kho hàng thành công.", result));
    }
}
