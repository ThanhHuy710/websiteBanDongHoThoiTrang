package com.stu.edu.vn.Backend.interfaces.dto.auth;

import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class ForgotPasswordRequest {
    @Email
    String email;
}
