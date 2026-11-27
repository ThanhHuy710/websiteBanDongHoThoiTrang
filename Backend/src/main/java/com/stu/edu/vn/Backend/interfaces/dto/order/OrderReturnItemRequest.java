package com.stu.edu.vn.Backend.interfaces.dto.order;

import com.stu.edu.vn.Backend.domain.model.OrderReturnCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderReturnItemRequest {

    @NotBlank(message = "Serial ID không được để trống")
    private String serialId;

    @NotNull(message = "Tình trạng sản phẩm không được để trống")
    private OrderReturnCondition condition;

    @Size(max = 500, message = "Ghi chú không được vượt quá 500 ký tự")
    private String note;
}
