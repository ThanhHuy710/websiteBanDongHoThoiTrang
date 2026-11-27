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
public class ProfitLossResponse {

    private Integer year;
    private BigDecimal currentMonthRevenue;
    private BigDecimal currentMonthCostOfGoods;
    private BigDecimal currentMonthGrossProfit;
    private BigDecimal grossMarginPercent;
    private List<MonthlyProfitLossDto> monthlyData;
}
