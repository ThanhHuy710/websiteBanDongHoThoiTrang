package com.stu.edu.vn.Backend.interfaces.dto.watchtype;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateWatchTypeRequest {

    @NotBlank(message = "Tên phân loại đồng hồ không được để trống")
    @Size(max = 100, message = "Tên phân loại đồng hồ không vượt quá 100 ký tự")
    private String name;
}
