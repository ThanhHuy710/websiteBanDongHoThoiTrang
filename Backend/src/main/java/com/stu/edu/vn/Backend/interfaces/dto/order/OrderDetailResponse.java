package com.stu.edu.vn.Backend.interfaces.dto.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.stu.edu.vn.Backend.interfaces.dto.inventory.InventorySerialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductVariantResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class OrderDetailResponse {
    private String id;
    private ProductVariantResponse variant;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
    private InventorySerialResponse physicalSerial;

    @JsonIgnore
    public String getProductName() {
        return variant != null && variant.getProduct() != null
                ? variant.getProduct().getName()
                : null;
    }

    @JsonIgnore
    public String getSku() {
        return variant != null ? variant.getSku() : null;
    }
}
