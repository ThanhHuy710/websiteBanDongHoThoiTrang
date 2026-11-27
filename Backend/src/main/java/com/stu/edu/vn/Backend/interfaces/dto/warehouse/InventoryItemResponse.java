package com.stu.edu.vn.Backend.interfaces.dto.warehouse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemResponse {
    private String variantId;
    private String productName;
    private String brandName;
    private String sku;
    private String colorScheme;
    private String strapMaterialName;
    private String imageUrl;
    private long stockQuantity;
}
