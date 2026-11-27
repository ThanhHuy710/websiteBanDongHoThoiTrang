package com.stu.edu.vn.Backend.interfaces.dto.importticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportTicketExcelResponse {
    
    private List<ExcelDetail> validDetails = new ArrayList<>();
    
    private List<String> errors = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExcelDetail {
        private String productId;
        private String variantId;
        private String sku;
        private Integer quantity;
        private Double unitPrice;
    }
}
