package com.stu.edu.vn.Backend.interfaces.dto.strapmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateStrapMaterialRequest {

    @NotBlank(message = "Tên chất liệu dây đeo không được để trống")
    @Size(max = 100, message = "Tên chất liệu dây đeo không vượt quá 100 ký tự")
    private String name;
}
