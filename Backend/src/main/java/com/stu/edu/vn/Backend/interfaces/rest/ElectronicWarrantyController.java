package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.warranty.ElectronicWarrantyService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.CreateElectronicWarrantyRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.ElectronicWarrantyResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.UpdateElectronicWarrantyRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/electronic-warranties")
@RequiredArgsConstructor
public class ElectronicWarrantyController {

    private final ElectronicWarrantyService warrantyService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<ElectronicWarrantyResponse>>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<ElectronicWarrantyResponse> result = warrantyService.getAllWarranties(search, page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bảo hành thành công", result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ElectronicWarrantyResponse>> getById(@PathVariable String id) {
        ElectronicWarrantyResponse result = warrantyService.getWarrantyById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin bảo hành thành công", result));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<PageResult<ElectronicWarrantyResponse>>> getByUserId(
            @PathVariable String userId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<ElectronicWarrantyResponse> result = warrantyService.getWarrantiesByUserId(userId, search, page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin bảo hành thành công", result));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ElectronicWarrantyResponse>> create(
            @Valid @RequestBody CreateElectronicWarrantyRequest request) {
        ElectronicWarrantyResponse result = warrantyService.createWarranty(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Tạo bảo hành thành công", result));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ElectronicWarrantyResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateElectronicWarrantyRequest request) {
        ElectronicWarrantyResponse result = warrantyService.updateWarranty(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bảo hành thành công", result));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        warrantyService.deleteWarranty(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa bảo hành thành công"));
    }
}
