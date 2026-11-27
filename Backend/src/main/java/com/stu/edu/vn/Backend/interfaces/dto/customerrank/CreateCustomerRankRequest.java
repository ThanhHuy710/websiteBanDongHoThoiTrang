package com.stu.edu.vn.Backend.interfaces.dto.customerrank;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CreateCustomerRankRequest {

    @NotBlank(message = "Tên hạng khách hàng không được để trống")
    @Size(max = 50, message = "Tên hạng khách hàng không vượt quá 50 ký tự")
    private String name;

    @NotNull(message = "Mức chi tiêu tối thiểu không được để trống")
    @DecimalMin(value = "0.00", message = "Mức chi tiêu tối thiểu phải lớn hơn hoặc bằng 0")
    private BigDecimal minSpend;

    @NotNull(message = "Phần trăm giảm giá không được để trống")
    @DecimalMin(value = "0.00", message = "Phần trăm giảm giá không được âm")
    @DecimalMax(value = "100.00", message = "Phần trăm giảm giá không vượt quá 100")
    private BigDecimal discountPercent;

    @NotNull(message = "Trạng thái miễn phí vận chuyển không được để trống")
    private Boolean isFreeShipping;
}
