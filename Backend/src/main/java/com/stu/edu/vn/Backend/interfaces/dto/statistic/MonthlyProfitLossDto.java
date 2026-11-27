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
public class MonthlyProfitLossDto {

    private Integer month;
    private String label;
    private BigDecimal revenue;
    private BigDecimal costOfGoods;
    private BigDecimal grossProfit;
}
