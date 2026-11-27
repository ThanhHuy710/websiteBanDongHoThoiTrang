package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.order.ShippingService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.shipping.CalculateFeeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.shipping.CalculateFeeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping", description = "APIs for shipping integration (GHN, etc.)")
public class ShippingController {

    private final ShippingService shippingService;

    @Operation(summary = "Calculate shipping fee", description = "Tính phí vận chuyển qua đối tác (VD: GHN)")
    @PostMapping("/calculate-fee")
    public ResponseEntity<ApiResponse<CalculateFeeResponse>> calculateFee(
            @Valid @RequestBody CalculateFeeRequest request) {
        CalculateFeeResponse response = shippingService.calculateFee(request);
        return ResponseEntity.ok(ApiResponse.success("Tính phí vận chuyển thành công.", response));
    }
}
