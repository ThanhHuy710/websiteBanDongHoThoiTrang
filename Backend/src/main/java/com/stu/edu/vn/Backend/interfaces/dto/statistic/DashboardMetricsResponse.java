package com.stu.edu.vn.Backend.interfaces.dto.statistic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardMetricsResponse {
    private BigDecimal totalRevenue;
    private Long totalSoldItems;
    private Long totalReturnedOrders;
    private List<TopProductDto> topProducts;
    private List<TopCustomerDto> topCustomers;
}
