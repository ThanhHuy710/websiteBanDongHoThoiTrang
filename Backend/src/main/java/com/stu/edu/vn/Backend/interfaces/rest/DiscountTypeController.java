package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.promotion.DiscountTypeService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountTypeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/discount-types")
@RequiredArgsConstructor
public class DiscountTypeController {

    private final DiscountTypeService discountTypeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DiscountTypeResponse>>> getAllDiscountTypes() {
        List<DiscountTypeResponse> response = discountTypeService.getAllDiscountTypes();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách loại giảm giá thành công", response));
    }
}
