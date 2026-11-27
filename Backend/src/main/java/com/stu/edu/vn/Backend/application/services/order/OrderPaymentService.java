package com.stu.edu.vn.Backend.application.services.order;

import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.domain.repository.OrderRepository;
import com.stu.edu.vn.Backend.domain.model.PaymentHistory;
import com.stu.edu.vn.Backend.domain.repository.PaymentHistoryRepository;
import com.stu.edu.vn.Backend.infrastructure.integration.vnpay.VnPayClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

// Tạo giao dịch VNPay và xử lý kết quả thanh toán bất đồng bộ.
@Service
@RequiredArgsConstructor
public class OrderPaymentService {

    private final VnPayClient vnPayClient;
    private final OrderFulfillmentService orderFulfillmentService;
    private final OrderRepository orderRepository;
    private final PaymentHistoryRepository paymentHistoryRepository;

    // Tạo URL thanh toán cho đơn hàng qua VNPay.
    public String createPaymentUrl(String orderId, BigDecimal amount, String ipAddress) {
        return vnPayClient.createPaymentUrl(orderId, amount, ipAddress);
    }
    // Xác minh IPN và cập nhật trạng thái thanh toán tương ứng.
    public Map<String, String> processIpn(Map<String, String> requestParams) {
        Map<String, String> response = new HashMap<>();
        try {
            if (!vnPayClient.validateSignature(requestParams)) {
                response.put("RspCode", "97");
                response.put("Message", "Invalid Checksum");
                return response;
            }

            String orderId = requestParams.get("vnp_TxnRef");
            String vnp_Amount = requestParams.get("vnp_Amount");
            String vnp_ResponseCode = requestParams.get("vnp_ResponseCode");
            String vnp_PayDate = requestParams.get("vnp_PayDate");

            Optional<Order> orderOpt = orderRepository.findById(orderId);
            if (orderOpt.isEmpty()) {
                response.put("RspCode", "01");
                response.put("Message", "Order not found");
                return response;
            }

            Order order = orderOpt.get();
            
            // Chia cho 100 theo yêu cầu
            long receivedAmount = Long.parseLong(vnp_Amount) / 100;

            if (order.getTotalAmount().longValue() != receivedAmount) {
                response.put("RspCode", "04");
                response.put("Message", "Invalid amount");
                return response;
            }

            // Kiểm tra trạng thái chống lặp
            if ("PAID".equalsIgnoreCase(order.getStatus()) || "PAYMENT_FAILED".equalsIgnoreCase(order.getStatus())) {
                response.put("RspCode", "02");
                response.put("Message", "Order already confirmed");
                return response;
            }

            String transactionStatus;
            if ("00".equals(vnp_ResponseCode)) {
                // Chỉ IPN đã xác thực chữ ký mới được đánh dấu đơn đã thanh toán.
                orderFulfillmentService.updatePaymentStatus(orderId, "PAID", null);
                transactionStatus = "SUCCESS";
            } else {
                // Thanh toán thất bại kết thúc đơn và hoàn số lượng đã giữ.
                orderFulfillmentService.updatePaymentStatus(
                        orderId,
                        "PAYMENT_FAILED",
                        "Thanh toán VNPAY thất bại. Mã lỗi: " + vnp_ResponseCode
                );
                transactionStatus = "FAILED";
            }

            // Ghi log vào payment_histories
            PaymentHistory history = new PaymentHistory();
            history.setId(UUID.randomUUID().toString());
            history.setOrder(order);
            history.setPaymentMethod(order.getPaymentMethod());
            history.setAmount(BigDecimal.valueOf(receivedAmount));
            history.setTransactionStatus(transactionStatus);
            
            LocalDateTime payDate = LocalDateTime.now();
            if (vnp_PayDate != null && vnp_PayDate.length() >= 14) {
                try {
                    java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                    payDate = LocalDateTime.parse(vnp_PayDate, dtf);
                } catch (Exception ignored) {
                }
            }
            history.setTransactionDate(payDate);
            
            paymentHistoryRepository.save(history);

            response.put("RspCode", "00");
            response.put("Message", "Confirm Success");

        } catch (Exception e) {
            response.put("RspCode", "99");
            response.put("Message", "Unknow error");
        }
        return response;
    }
}
