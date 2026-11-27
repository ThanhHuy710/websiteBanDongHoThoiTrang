package com.stu.edu.vn.Backend.interfaces.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserUpdateRequest {

    @Size(max = 100, message = "Keycloak UUID không vượt quá 100 ký tự")
    private String keycloakUuid;

    @NotBlank(message = "Tên tài khoản không được để trống")
    @Size(max = 50, message = "Tên tài khoản không vượt quá 50 ký tự")
    private String username;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 150, message = "Họ và tên không vượt quá 150 ký tự")
    private String fullName;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 100, message = "Email không vượt quá 100 ký tự")
    private String email;

    @Size(max = 15, message = "Số điện thoại không vượt quá 15 ký tự")
    private String phoneNumber;

    @Size(max = 255, message = "URL ảnh đại diện không vượt quá 255 ký tự")
    private String avatarUrl;

    @Size(max = 10, message = "Giới tính không vượt quá 10 ký tự")
    private String gender;

    private java.time.LocalDate dateOfBirth;
    @Size(max = 36, message = "Mã chi nhánh phải đúng định dạng UUID 36 ký tự")
    private String branchId;

    private Integer toProvinceId;
    private Integer toDistrictId;
    private String toWardCode;
    private String detailedAddress;
}
