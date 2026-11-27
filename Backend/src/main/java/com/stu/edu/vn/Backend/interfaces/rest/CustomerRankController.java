package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.auth.CustomerRankService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.CreateCustomerRankRequest;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.CustomerRankResponse;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.UpdateCustomerRankRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Customer Ranks", description = "Quản lý hạng và đặc quyền khách hàng VIP.")
@RestController
@RequestMapping("/v1/customer-ranks")
@RequiredArgsConstructor
public class CustomerRankController {

    private final CustomerRankService customerRankService;

    @Operation(summary = "Lấy danh sách hạng khách hàng")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<CustomerRankResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách hạng khách hàng thành công.",
                customerRankService.getAll(page, size)
        ));
    }

    @Operation(summary = "Lấy chi tiết hạng khách hàng")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerRankResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy thông tin hạng khách hàng thành công.",
                customerRankService.getById(id)
        ));
    }

    @Operation(summary = "Tạo hạng khách hàng")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomerRankResponse>> create(
            @Valid @RequestBody CreateCustomerRankRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Tạo hạng khách hàng thành công.",
                customerRankService.create(request)
        ));
    }

    @Operation(summary = "Cập nhật hạng khách hàng")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomerRankResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateCustomerRankRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Cập nhật hạng khách hàng thành công.",
                customerRankService.update(id, request)
        ));
    }

    @Operation(summary = "Xóa mềm hạng khách hàng")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        customerRankService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa hạng khách hàng thành công."));
    }
}
