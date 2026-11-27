package com.stu.edu.vn.Backend.interfaces.dto.movementtype;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateMovementTypeRequest {

    @NotBlank(message = "Tên loại bộ máy không được để trống")
    @Size(max = 100, message = "Tên loại bộ máy không vượt quá 100 ký tự")
    private String name;
}
