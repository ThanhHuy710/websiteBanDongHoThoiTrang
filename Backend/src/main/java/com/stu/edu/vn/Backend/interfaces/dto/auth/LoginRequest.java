package com.stu.edu.vn.Backend.interfaces.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {
    @NotBlank(message = "Tên tài khoản không được để trống")
    @Size(max = 50, message = "Tên tài khoản không vượt quá 50 ký tự")
    String username;

    @Size(min = 6, message = "INVALID_PASSWORD")
//  @Pattern(regexp = "^(?=.*_)(?=.*\\d)[a-z\\d_]{5,15}$", message = "Có gạch _,có chữ thường,cấm in hoa,5-15")
    String password;
}
