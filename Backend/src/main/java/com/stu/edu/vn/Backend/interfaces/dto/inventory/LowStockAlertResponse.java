package com.stu.edu.vn.Backend.interfaces.dto.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LowStockAlertResponse {

    private String variantId;
    private String sku;
    private String productName;
    private long totalStock;
    private int lowStockThreshold;
}
