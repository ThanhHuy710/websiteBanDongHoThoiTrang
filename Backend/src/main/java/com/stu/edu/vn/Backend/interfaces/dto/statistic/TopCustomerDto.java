package com.stu.edu.vn.Backend.interfaces.dto.statistic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopCustomerDto {
    private String userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private Long totalOrders;
    private BigDecimal totalSpent;
}
