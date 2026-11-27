package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.order.OrderPaymentService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/payment/vnpay")
@RequiredArgsConstructor
public class VnPayController {

    private final OrderPaymentService orderPaymentService;

    @GetMapping("/create-url")
    public ApiResponse<String> createUrl(
            @RequestParam String orderId,
            @RequestParam BigDecimal amount,
            HttpServletRequest request) {
        
        String ipAddress = request.getHeader("X-FORWARDED-FOR");
        if (ipAddress == null) {
            ipAddress = request.getRemoteAddr();
        }
        String url = orderPaymentService.createPaymentUrl(orderId, amount, ipAddress);
        return ApiResponse.success("Tạo URL thanh toán thành công", url);
    }

    @GetMapping(value = "/ipn", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> ipn(HttpServletRequest request) {
        
        Map<String, String[]> parameterMap = request.getParameterMap();
        Map<String, String> requestParams = new HashMap<>();
        
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (entry.getValue() != null && entry.getValue().length > 0) {
                requestParams.put(entry.getKey(), entry.getValue()[0]);
            }
        }
        
        return orderPaymentService.processIpn(requestParams);
    }
}
