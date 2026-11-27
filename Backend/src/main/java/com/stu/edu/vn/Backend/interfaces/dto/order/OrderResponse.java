package com.stu.edu.vn.Backend.interfaces.dto.order;

import com.stu.edu.vn.Backend.interfaces.dto.branch.BranchResponse;
import com.stu.edu.vn.Backend.interfaces.dto.payment.PaymentMethodResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OrderResponse {
    private String id;
    private UserResponse user;
    private String userName;
    private BigDecimal totalAmount;
    private String status;
    private String shippingAddress;
    private LocalDateTime createdAt;
    private String cancelReason;
    private PaymentMethodResponse paymentMethod;
    private BranchResponse branch;
    private List<OrderDetailResponse> details;
}
