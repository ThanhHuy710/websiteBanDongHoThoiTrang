package com.stu.edu.vn.Backend.interfaces.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderUpdateRequest {

    @NotBlank(message = "Trạng thái đơn hàng không được để trống")
    @Size(max = 30, message = "Trạng thái đơn hàng không vượt quá 30 ký tự")
    private String status;

    private String cancelReason;
}
