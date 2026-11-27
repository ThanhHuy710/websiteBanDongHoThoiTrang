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
public class ProductPerformanceDto {

    private String productName;
    private String sku;
    private String imageUrl;
    private Long quantitySold;
    private BigDecimal revenue;
    private BigDecimal profit;
}
