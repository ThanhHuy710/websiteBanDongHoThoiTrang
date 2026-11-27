package com.stu.edu.vn.Backend.interfaces.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ProcessOrderReturnRequest {

    @NotEmpty(message = "Danh sách serial kiểm tra không được để trống")
    private List<@Valid OrderReturnItemRequest> items;
}
