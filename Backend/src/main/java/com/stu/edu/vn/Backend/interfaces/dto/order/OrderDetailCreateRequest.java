package com.stu.edu.vn.Backend.interfaces.dto.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderDetailCreateRequest {

    @NotBlank(message = "Mã biến thể sản phẩm không được để trống")
    @Size(max = 36, message = "Mã biến thể sản phẩm phải đúng định dạng UUID 36 ký tự")
    private String variantId;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng mua tối thiểu là 1")
    private Integer quantity;
}
