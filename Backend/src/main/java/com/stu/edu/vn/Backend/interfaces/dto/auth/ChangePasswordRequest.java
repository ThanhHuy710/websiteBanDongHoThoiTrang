package com.stu.edu.vn.Backend.interfaces.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChangePasswordRequest {
    @NotBlank(message = "Tên tài khoản không được để trống")
    @Size(max = 30, message = "Tên tài khoản không vượt quá 30 ký tự")
    String username;
    @NotBlank(message = "Mật khẩu cũ không được để trống")
    @Size(min = 6, message = "Mật khẩu không thấp hơn 6 kí tự")
    String oldPassword;

    @NotBlank(message = "Mật khẩu mới không được để trống")
    @Size(min = 6, message = "Mật khẩu không thấp hơn 6 kí tự")
    String newPassword;
}
