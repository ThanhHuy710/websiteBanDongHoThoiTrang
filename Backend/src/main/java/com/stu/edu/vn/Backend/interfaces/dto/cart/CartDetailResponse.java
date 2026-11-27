package com.stu.edu.vn.Backend.interfaces.dto.cart;

import com.stu.edu.vn.Backend.interfaces.dto.product.ProductVariantResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CartDetailResponse {
    private String id;
    private ProductVariantResponse variant;
    private Integer quantity;
}
