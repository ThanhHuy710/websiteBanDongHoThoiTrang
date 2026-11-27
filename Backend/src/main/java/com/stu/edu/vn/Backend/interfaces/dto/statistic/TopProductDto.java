package com.stu.edu.vn.Backend.interfaces.dto.statistic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopProductDto {
    private String variantId;
    private String sku;
    private String productName;
    private String colorScheme;
    private Long totalQuantitySold;
}
