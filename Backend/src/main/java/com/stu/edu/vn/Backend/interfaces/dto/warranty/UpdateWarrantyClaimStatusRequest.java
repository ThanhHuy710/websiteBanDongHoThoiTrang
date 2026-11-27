package com.stu.edu.vn.Backend.interfaces.dto.warranty;

import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class UpdateWarrantyClaimStatusRequest {

    @NotNull(message = "Trạng thái xử lý không được để trống")
    private WarrantyProcessingStatus status;

    @Size(max = 5000, message = "Phương án sửa chữa không vượt quá 5000 ký tự")
    private String repairSolution;

    @Size(max = 5000, message = "Ghi chú vận chuyển không vượt quá 5000 ký tự")
    private String shippingNote;

    @DecimalMin(value = "0.00", message = "Chi phí dự kiến không được âm")
    private BigDecimal estimatedCost;
}
