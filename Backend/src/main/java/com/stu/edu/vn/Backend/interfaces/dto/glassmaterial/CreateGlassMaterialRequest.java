package com.stu.edu.vn.Backend.interfaces.dto.glassmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateGlassMaterialRequest {

    @NotBlank(message = "Tên chất liệu kính không được để trống")
    @Size(max = 100, message = "Tên chất liệu kính không vượt quá 100 ký tự")
    private String name;
}
