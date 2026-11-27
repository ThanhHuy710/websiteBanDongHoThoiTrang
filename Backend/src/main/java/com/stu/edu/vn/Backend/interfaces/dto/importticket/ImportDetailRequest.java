package com.stu.edu.vn.Backend.interfaces.dto.importticket;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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
public class ImportDetailRequest {

    @NotBlank(message = "Mã biến thể sản phẩm không được để trống")
    @Size(max = 36, message = "Mã biến thể sản phẩm phải đúng định dạng UUID 36 ký tự")
    private String variantId;

    @NotNull(message = "Số lượng nhập không được để trống")
    @Min(value = 1, message = "Số lượng nhập tối thiểu là 1")
    private Integer quantity;

    @NotNull(message = "Đơn giá nhập không được để trống")
    @DecimalMin(value = "0.0", message = "Đơn giá nhập không được âm")
    private BigDecimal unitPrice;
}
