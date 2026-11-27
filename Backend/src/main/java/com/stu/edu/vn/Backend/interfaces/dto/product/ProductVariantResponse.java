package com.stu.edu.vn.Backend.interfaces.dto.product;

import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.StrapMaterialResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ProductVariantResponse {
    private String id;
    private ProductSummaryResponse product;
    private String sku;
    private StrapMaterialResponse strapMaterial;
    private String colorScheme;
    private BigDecimal listedPrice;
    private Integer lowStockThreshold;
    private String imageUrl;
    private Integer quantity;
}
