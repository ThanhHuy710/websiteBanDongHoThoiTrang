package com.stu.edu.vn.Backend.interfaces.dto.importticket;

import com.stu.edu.vn.Backend.interfaces.dto.product.ProductVariantResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ImportTicketDetailResponse {
    private String id;
    private ProductVariantResponse variant;
    private Integer quantity;
    private BigDecimal unitPrice;
}
