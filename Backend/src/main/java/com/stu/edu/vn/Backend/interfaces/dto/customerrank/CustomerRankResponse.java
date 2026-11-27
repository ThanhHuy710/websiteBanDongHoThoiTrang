package com.stu.edu.vn.Backend.interfaces.dto.customerrank;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CustomerRankResponse {

    private String id;
    private String name;
    private BigDecimal minSpend;
    private BigDecimal discountPercent;
    private Boolean isFreeShipping;
}
