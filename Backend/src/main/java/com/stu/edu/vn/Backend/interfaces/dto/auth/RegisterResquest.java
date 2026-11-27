package com.stu.edu.vn.Backend.interfaces.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterResquest {
    @NotBlank(message = "Tên tài khoản không được để trống")
    @Size(max = 50, message = "Tên tài khoản không vượt quá 50 ký tự")
    private String username;

    @NotBlank(message = "Tên tài khoản không được để trống")
    @Size(min = 6, message = "password không thấp hơn 6 kí tự")
    String password;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 150, message = "Họ và tên không vượt quá 150 ký tự")
    private String fullName;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 100, message = "Email không vượt quá 100 ký tự")
    private String email;

    @Size(max = 15, message = "Số điện thoại không vượt quá 15 ký tự")
    private String phoneNumber;


    @Size(max = 36, message = "Mã chi nhánh phải đúng định dạng UUID 36 ký tự")
    private String branchId;
}
