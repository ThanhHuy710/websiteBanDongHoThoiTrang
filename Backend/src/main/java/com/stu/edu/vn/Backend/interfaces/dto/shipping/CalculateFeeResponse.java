package com.stu.edu.vn.Backend.interfaces.dto.shipping;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CalculateFeeResponse {
    private String branchId;
    private Long totalFee;
    private Long serviceFee;
    private Long insuranceFee;
}
