package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.promotion.DiscountService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/v1/discounts")
@RequiredArgsConstructor
public class DiscountController {

    private final DiscountService discountService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DiscountCodeResponse>> createDiscountCode(
            @Valid @RequestBody DiscountCodeCreateRequest request) {
        DiscountCodeResponse response = discountService.createDiscountCode(request);
        return ResponseEntity.ok(ApiResponse.success("Tạo mã giảm giá thành công", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResult<DiscountCodeResponse>>> getAllDiscountCodes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<DiscountCodeResponse> response = discountService.getAllDiscountCodes(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách mã giảm giá thành công", response));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResult<DiscountCodeResponse>>> advancedSearch(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String typeId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<DiscountCodeResponse> response = discountService.advancedSearch(
                keyword, typeId, status, sortBy, sortDirection, page, size);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm mã giảm giá thành công", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DiscountCodeResponse>> updateDiscountCode(
            @PathVariable String id,
            @Valid @RequestBody DiscountCodeUpdateRequest request) {
        DiscountCodeResponse response = discountService.updateDiscountCode(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật mã giảm giá thành công", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDiscountCode(@PathVariable String id) {
        discountService.deleteDiscountCode(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa mã giảm giá thành công"));
    }

    @GetMapping("/check/{code}")
    public ResponseEntity<ApiResponse<DiscountCodeResponse>> checkDiscountCode(@PathVariable String code) {
        DiscountCodeResponse response = discountService.getDiscountByCode(code);
        return ResponseEntity.ok(ApiResponse.success("Mã giảm giá hợp lệ.", response));
    }
}
