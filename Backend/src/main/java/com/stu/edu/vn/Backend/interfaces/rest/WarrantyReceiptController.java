package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.warranty.WarrantyReceiptService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.CreateWarrantyClaimRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.UpdateWarrantyClaimStatusRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.WarrantyClaimResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Warranty Claims", description = "Gửi và xử lý yêu cầu bảo hành online.")
@RestController
@RequestMapping("/v1/warranty-claims")
@RequiredArgsConstructor
public class WarrantyReceiptController {

    private final WarrantyReceiptService warrantyReceiptService;

    @Operation(summary = "Lấy tất cả yêu cầu bảo hành (không lọc)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<PageResult<WarrantyClaimResponse>>> getAll(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách yêu cầu bảo hành thành công.",
                warrantyReceiptService.getAll(authentication.getName(), page, size)
        ));
    }

    @Operation(summary = "Tìm kiếm nâng cao yêu cầu bảo hành")
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<PageResult<WarrantyClaimResponse>>> advancedSearch(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) WarrantyProcessingStatus status,
            @RequestParam(defaultValue = "DESC") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                "Tìm kiếm yêu cầu bảo hành thành công.",
                warrantyReceiptService.advancedSearch(authentication.getName(), search, status, sortDir, page, size)
        ));
    }

    @Operation(summary = "Lấy yêu cầu bảo hành của khách hàng đang đăng nhập")
    @GetMapping("/mine")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PageResult<WarrantyClaimResponse>>> getMine(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy yêu cầu bảo hành của bạn thành công.",
                warrantyReceiptService.getMyClaims(authentication.getName(), page, size)
        ));
    }

    @Operation(summary = "Lấy chi tiết yêu cầu bảo hành")
    @GetMapping("/{id}")
    @PreAuthorize("@warrantyReceiptService.canAccessClaim(#id, authentication.name)")
    public ResponseEntity<ApiResponse<WarrantyClaimResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy chi tiết yêu cầu bảo hành thành công.",
                warrantyReceiptService.getById(id)
        ));
    }

    @Operation(summary = "Khách hàng gửi yêu cầu bảo hành online")
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<WarrantyClaimResponse>> create(
            Authentication authentication,
            @Valid @RequestBody CreateWarrantyClaimRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Gửi yêu cầu bảo hành thành công.",
                warrantyReceiptService.createOnlineClaim(authentication.getName(), request)
        ));
    }

    @Operation(summary = "Nhân viên cập nhật trạng thái yêu cầu bảo hành")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<WarrantyClaimResponse>> updateStatus(
            @PathVariable String id,
            Authentication authentication,
            @Valid @RequestBody UpdateWarrantyClaimStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Cập nhật trạng thái yêu cầu bảo hành thành công.",
                warrantyReceiptService.updateStatus(id, authentication.getName(), request)
        ));
    }

    @Operation(summary = "Xóa mềm yêu cầu bảo hành")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable String id,
            Authentication authentication) {
        warrantyReceiptService.delete(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Xóa yêu cầu bảo hành thành công."));
    }
}
