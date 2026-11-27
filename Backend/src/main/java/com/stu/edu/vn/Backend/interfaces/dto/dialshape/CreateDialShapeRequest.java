package com.stu.edu.vn.Backend.interfaces.dto.dialshape;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateDialShapeRequest {

    @NotBlank(message = "Tên kiểu dáng mặt không được để trống")
    @Size(max = 100, message = "Tên kiểu dáng mặt không vượt quá 100 ký tự")
    private String name;
}
