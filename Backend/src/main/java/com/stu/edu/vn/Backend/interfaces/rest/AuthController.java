package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.auth.AuthService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.RefreshTokenRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.ChangePasswordRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.ForgotPasswordRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.LoginRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.RegisterResquest;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.TokenExchangeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserDetailResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Authentication",
        description = "Authentication endpoints including login, registration, token refresh, and logout. All responses are wrapped in a uniform ApiResponse<T> envelope."
)
@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(
            summary = "User Login",
            description = "Authenticates a user via Username and Password and returns token details."
    )
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenExchangeResponse>> login(@Valid @RequestBody LoginRequest request) {
        TokenExchangeResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful.", response));
    }

    @Operation(
            summary = "Register a new user account",
            description = "Registers a new user account both locally and in Keycloak Identity Provider."
    )
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDetailResponse>> register(@Valid @RequestBody RegisterResquest request) {
        UserDetailResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Đăng ký thành công, vui lòng kiểm tra email để xác thực tài khoản", response));
    }

    @Operation(
            summary = "Refresh Token",
            description = "Exchanges a valid refresh token for a new set of access and refresh tokens."
    )
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenExchangeResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        TokenExchangeResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully.", response));
    }

    @Operation(
            summary = "User Logout",
            description = "Logs out a user and invalidates the user's active session in Keycloak."
    )
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        String response = authService.logout(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    @Operation(
            summary = "Change User Password",
            description = "Changes the password of a specific user. Requires the user ID in the path and the new password in the request body."
    )
    @PostMapping("/change-password/{userId}")
    public ResponseEntity<ApiResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request
    , @PathVariable String userId) {
        String response = authService.changePassword(request,userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    @Operation(
            summary = "Forgot Password",
            description = "Generates a new random password for the user by their email address and sends it to their registered email."
    )
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        String response = authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(
            summary = "Sync Google User",
            description = "Synchronizes a user logged in via Google (Keycloak) to the local database."
    )
    @PostMapping("/sync-google")
    public ResponseEntity<ApiResponse<String>> syncGoogle() {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken jwtAuth) {
            authService.syncGoogleUser(jwtAuth.getToken());
            return ResponseEntity.ok(ApiResponse.success("User synchronized successfully"));
        }
        throw new RuntimeException("Xác thực thất bại: Không tìm thấy JWT Token");
    }
}
