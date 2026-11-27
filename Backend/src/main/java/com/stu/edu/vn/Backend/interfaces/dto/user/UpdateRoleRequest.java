package com.stu.edu.vn.Backend.interfaces.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRoleRequest {
    @NotBlank(message = "Tên vai trò không được để trống")
    private String roleName;
}
