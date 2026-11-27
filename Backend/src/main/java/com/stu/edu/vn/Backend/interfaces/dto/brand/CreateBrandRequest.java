package com.stu.edu.vn.Backend.interfaces.dto.brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateBrandRequest {

    @NotBlank(message = "Tên thương hiệu không được để trống")
    @Size(max = 100, message = "Tên thương hiệu không vượt quá 100 ký tự")
    private String name;

    @NotBlank(message = "Slug không được để trống")
    @Size(max = 100, message = "Slug không vượt quá 100 ký tự")
    private String slug;

    @NotBlank(message = "Mã xuất xứ không được để trống")
    @Size(max = 36, message = "Mã xuất xứ phải đúng định dạng UUID 36 ký tự")
    private String originId;
}
