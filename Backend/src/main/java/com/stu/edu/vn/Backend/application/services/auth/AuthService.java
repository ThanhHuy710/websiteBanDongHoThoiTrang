package com.stu.edu.vn.Backend.application.services.auth;

import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.domain.service.UserDomainService;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.IdentityClient;
import com.stu.edu.vn.Backend.infrastructure.integration.sendmail.SendMailClient;
import com.stu.edu.vn.Backend.infrastructure.utils.PasswordGenerator;
import com.stu.edu.vn.Backend.interfaces.dto.RefreshTokenRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.ChangePasswordRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.ForgotPasswordRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.LoginRequest;
import com.stu.edu.vn.Backend.interfaces.dto.auth.RegisterResquest;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.Credential;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.RoleRepresentation;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.TokenExchangeResponse;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.UserCreationParam;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserDetailResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.UserMapper;
import feign.FeignException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

// Điều phối đăng nhập, đăng ký và đồng bộ tài khoản với hệ thống định danh.
@Service
@RequiredArgsConstructor
public class AuthService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

    private final IdentityClient identityClient;
    // Các thành phần phục vụ đăng ký và lưu hồ sơ người dùng.
    private final BranchRepository branchRepository;
    private final UserDomainService userDomainService;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    // Thành phần gửi email khôi phục tài khoản.
    private final SendMailClient sendMailClient;
    
    @Value("${idp.client-id}")
    @NonFinal
    String clientId;

    @Value("${idp.client-secret}")
    @NonFinal
    String clientSecret;

    // Xác thực tài khoản và đổi thông tin đăng nhập lấy token.
    public TokenExchangeResponse login(@Valid LoginRequest loginRequest) {
        // Gọi hệ thống định danh và giữ nguyên lỗi xác thực trả về.
        try {
            String identifier = loginRequest.getUsername().trim();
            String keycloakUsername = identifier;
            // Chuyển email về username vì Keycloak đăng nhập theo username.
            if (identifier.contains("@")) {
                keycloakUsername = userRepository.findByEmail(identifier)
                        .map(User::getUsername)
                        .orElse(identifier);
            }

            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "password");
            params.put("client_id", clientId);
            params.put("client_secret", clientSecret);
            params.put("username", keycloakUsername);
            params.put("password", loginRequest.getPassword());
            params.put("scope", "openid");

            return identityClient.exchangeToken(params);
        } catch (FeignException exception) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        } catch (Exception exception) {
            LOGGER.error("Không thể kết nối hệ thống định danh khi đăng nhập", exception);
            throw new BusinessException(ErrorCode.IDENTITY_PROVIDER_ERROR);
        }
    }

    // Làm mới phiên đăng nhập bằng refresh token hiện tại.
    public TokenExchangeResponse refreshToken(@Valid RefreshTokenRequest request)
    {
        // Trao đổi refresh token với hệ thống định danh.
        try {
            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "refresh_token");
            params.put("client_id", clientId);
            params.put("client_secret", clientSecret);
            params.put("refresh_token",request.getRefreshToken());
            params.put("scope", "openid offline_access");

            return identityClient.exchangeToken(params);
        } catch (FeignException exception) {
            throw new BusinessException(ErrorCode.UNAUTHENTICATED, "Phiên đăng nhập đã hết hạn hoặc không hợp lệ.");
        } catch (Exception exception) {
            LOGGER.error("Không thể kết nối hệ thống định danh khi làm mới token", exception);
            throw new BusinessException(ErrorCode.IDENTITY_PROVIDER_ERROR);
        }
    }

    // Thu hồi phiên đăng nhập trên hệ thống định danh.
    public String logout(@Valid RefreshTokenRequest request)
    {
        // Gửi refresh token để kết thúc phiên Keycloak.
        try {
            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "logout");
            params.put("client_id", clientId);
            params.put("client_secret", clientSecret);
            params.put("refresh_token",request.getRefreshToken());
            params.put("scope", "openid offline_access");

            identityClient.logout(params);
            return "Logged out successfully";
        } catch (FeignException exception) {
            throw new BusinessException(ErrorCode.UNAUTHENTICATED, "Phiên đăng nhập không hợp lệ hoặc đã kết thúc.");
        } catch (Exception exception) {
            LOGGER.error("Không thể kết nối hệ thống định danh khi đăng xuất", exception);
            throw new BusinessException(ErrorCode.IDENTITY_PROVIDER_ERROR);
        }
    }

    // Tạo đồng thời tài khoản Keycloak và hồ sơ người dùng nội bộ.
    @Transactional
    public UserDetailResponse register(RegisterResquest request) {
        String adminToken = null;
        String identityUserId = null;
        try {
            request.setUsername(request.getUsername().trim());
            request.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));

            // Chỉ chấp nhận chi nhánh đang tồn tại khi request có branchId.
            if (request.getBranchId() != null && !request.getBranchId().isBlank()) {
                // Từ chối đăng ký khi chi nhánh được chọn không tồn tại.
                if (!branchRepository.existsById(request.getBranchId())) {
                    throw new BusinessException(ErrorCode.BRANCH_NOT_FOUND);
                }
            }

            // Kiểm tra trùng username và email trước khi tạo dữ liệu bên ngoài.
            User user = userMapper.requestToDomain(request);
            user.setRole("CUSTOMER");
            userDomainService.validateForCreation(user);

            // Lấy quyền quản trị để tạo và gán vai trò trên Keycloak.
            adminToken = getAdminToken();
            // Tạo tài khoản Keycloak và yêu cầu xác thực email.
            var creationResponse = identityClient.createUser(
                    "Bearer " + adminToken,
                    UserCreationParam.builder()
                            .username(request.getUsername())
                            .email(request.getEmail())
                            .enabled(true)
                            .emailVerified(false)
                            .requiredActions(Collections.singletonList("VERIFY_EMAIL"))
                            .credentials(List.of(Credential.builder()
                                    .type("password")
                                    .temporary(false)
                                    .value(request.getPassword())
                                    .build()))
                            .build());

            identityUserId = extractUserId(creationResponse);
            // Mọi tài khoản tự đăng ký được gán vai trò khách hàng.
            RoleRepresentation userRole = identityClient.getRoleByName("Bearer " + adminToken, "CUSTOMER");

            // Đồng bộ vai trò CUSTOMER vào tài khoản vừa tạo.
            identityClient.assignRole(
                    "Bearer " + adminToken,
                    identityUserId,
                    List.of(userRole)
            );

            // Hoàn thiện hồ sơ domain bằng mã định danh do Keycloak cấp.
            user.setId(identityUserId);
            user.setKeycloakUuid(identityUserId);
            user.setRole(userRole.getName());
            User savedUser = userRepository.save(user);

            // Gửi email xác thực nhưng không hủy đăng ký nếu dịch vụ mail lỗi.
            try {
                identityClient.executeActionsEmail(
                        "Bearer " + adminToken,
                        identityUserId,
                        List.of("VERIFY_EMAIL")
                );
            } catch (Exception exception) {
                // Ghi nhận lỗi để người dùng có thể yêu cầu gửi lại sau.
                LOGGER.warn("Không thể gửi email xác thực Keycloak cho user {}", identityUserId, exception);
            }

            return userMapper.domainToDetailResponse(savedUser);
        } catch (BusinessException exception) {
            deleteIdentityUserQuietly(adminToken, identityUserId);
            throw exception;
        } catch (FeignException exception) {
            deleteIdentityUserQuietly(adminToken, identityUserId);
            if (exception.status() == 409) {
                throw new BusinessException(ErrorCode.USER_EXISTED, "Tài khoản đã tồn tại trên hệ thống xác thực.");
            }
            LOGGER.error("Keycloak từ chối yêu cầu đăng ký", exception);
            throw new BusinessException(ErrorCode.IDENTITY_PROVIDER_ERROR);
        } catch (Exception exception) {
            deleteIdentityUserQuietly(adminToken, identityUserId);
            LOGGER.error("Đăng ký thất bại sau khi xử lý hệ thống định danh", exception);
            throw new BusinessException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    // Sinh mật khẩu tạm, gửi email thành công rồi mới cập nhật Keycloak.
    public String forgotPassword(ForgotPasswordRequest request)
    {
        // Xác định đúng tài khoản nhận mật khẩu khôi phục.
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));

        String randomPassword = PasswordGenerator.generateRandomPassword(10);

        // Chuẩn bị nội dung email chứa mật khẩu tạm.
        String htmlBody = """
        <h2>Khôi phục mật khẩu</h2>
        
        <p>Xin chào,</p>
        
        <p>Bạn đã yêu cầu khôi phục mật khẩu cho tài khoản của mình.</p>
        
        <p>Mật khẩu mới của bạn là:</p>
        
        <h3>%s</h3>
        
        <p>Vui lòng đăng nhập và thay đổi mật khẩu ngay sau khi đăng nhập thành công.</p>
        
        <p>Trân trọng.</p>
        """.formatted(randomPassword);

        // Gửi mật khẩu tạm trước để không đổi credential khi email thất bại.
        try {
            sendMailClient.sendHtmlEmailSynchronously(
                    user.getEmail(),
                    "Khôi phục mật khẩu",
                    htmlBody
            );
        } catch (Exception exception) {
            LOGGER.error("Không thể gửi email khôi phục mật khẩu cho user {}", user.getId(), exception);
            throw new BusinessException(ErrorCode.EMAIL_DELIVERY_FAILED);
        }

        // Chỉ đổi mật khẩu Keycloak sau khi email đã được gửi thành công.
        String identityUserId = user.getKeycloakUuid() != null ? user.getKeycloakUuid() : user.getId();
        changePasswordKeyCloak(randomPassword, identityUserId);
        return "Mật khẩu mới đã được gửi tới email của bạn.";
    }

    // Xác thực mật khẩu cũ trước khi cập nhật mật khẩu mới.
    public String changePassword(@Valid ChangePasswordRequest request, String userId)
    {
        // Bước 1: Xác định người dùng cần đổi mật khẩu.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));

        // Bước 2: Xác nhận mật khẩu cũ bằng luồng đăng nhập Keycloak.
        try {
            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "password");
            params.put("client_id", clientId);
            params.put("client_secret", clientSecret);
            params.put("username", request.getUsername());
            params.put("password", request.getOldPassword());
            params.put("scope", "openid");

            identityClient.exchangeToken(params);
        } catch (FeignException exception) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Mật khẩu cũ không chính xác.");
        } catch (Exception exception) {
            LOGGER.error("Không thể xác thực mật khẩu cũ cho user {}", userId, exception);
            throw new BusinessException(ErrorCode.IDENTITY_PROVIDER_ERROR);
        }

        // Bước 3: Cập nhật mật khẩu mới sau khi xác thực thành công.
        return changePasswordKeyCloak(request.getNewPassword(), userId);
    }

    // Cập nhật trực tiếp credential của người dùng trên Keycloak.
    public String changePasswordKeyCloak(String password, String userId)
    {
        try {
            String token = getAdminToken();
            Credential credential = Credential.builder()
                    .type("password")
                    .value(password)
                    .temporary(false)
                    .build();
            
            // Dùng token quản trị để thay credential của tài khoản.
            identityClient.changePassword(
                    "Bearer " + token,
                    userId,
                    credential
            );
            return "Changed Password";
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Không thể đổi mật khẩu Keycloak cho user {}", userId, exception);
            throw new BusinessException(ErrorCode.IDENTITY_PROVIDER_ERROR);
        }
    }

    // Lấy access token dịch vụ để thực hiện tác vụ quản trị Keycloak.
    public String getAdminToken() {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "client_credentials");
            params.put("client_id", clientId);
            params.put("client_secret", clientSecret);
            params.put("scope", "openid");

            var token = identityClient.exchangeToken(params);
            return token.getAccessToken();
        } catch (Exception exception) {
            LOGGER.error("Không thể lấy admin token từ hệ thống định danh", exception);
            throw new BusinessException(ErrorCode.IDENTITY_PROVIDER_ERROR);
        }
    }

    // Trích mã người dùng từ Location header sau khi Keycloak tạo tài khoản.
    private String extractUserId(ResponseEntity<?> response) {
        if (response.getHeaders().get("Location") == null || response.getHeaders().get("Location").isEmpty()) {
            throw new BusinessException(
                    ErrorCode.IDENTITY_PROVIDER_ERROR,
                    "Hệ thống xác thực không trả về mã tài khoản vừa tạo."
            );
        }
        String location = response.getHeaders().get("Location").getFirst();
        String[] splitedStr = location.split("/");
        return splitedStr[splitedStr.length - 1];
    }

    // Xóa tài khoản Keycloak đã tạo nếu các bước đăng ký phía sau thất bại.
    private void deleteIdentityUserQuietly(String adminToken, String identityUserId) {
        if (adminToken == null || identityUserId == null) {
            return;
        }
        try {
            identityClient.deleteUser("Bearer " + adminToken, identityUserId);
        } catch (Exception cleanupException) {
            LOGGER.error(
                    "Không thể rollback tài khoản Keycloak {} sau khi đăng ký thất bại",
                    identityUserId,
                    cleanupException
            );
        }
    }

    // Đồng bộ hồ sơ đăng nhập Google vào cơ sở dữ liệu nội bộ.
    @Transactional
    public void syncGoogleUser(Jwt jwt) {
        String keycloakUuid = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        String givenName = jwt.getClaimAsString("given_name");
        String familyName = jwt.getClaimAsString("family_name");
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        
        // Bước 1: Kiểm tra các claim bắt buộc từ Google.
        if (keycloakUuid == null || keycloakUuid.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Token không chứa Keycloak UUID.");
        }
        if (email == null || email.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Token không chứa email người dùng.");
        }

        // Bước 2: Chuẩn hóa username và tên hiển thị từ JWT.
        String username = (preferredUsername != null && !preferredUsername.isBlank()) ? preferredUsername : email;
        String fullName = (familyName != null ? familyName + " " : "") + (givenName != null ? givenName : "");
        if (fullName.isBlank()) {
            fullName = username; // Fallback nếu Google không trả về tên
        }

        // Bước 3: Bỏ qua tài khoản đã được đồng bộ theo Keycloak UUID.
        java.util.Optional<User> existingUserOpt = userRepository.findById(keycloakUuid);
        if (existingUserOpt.isPresent()) {
            return; // User đã tồn tại và đồng bộ trước đó
        }

        // Liên kết tài khoản cùng email để tránh tạo hồ sơ trùng.
        existingUserOpt = userRepository.findByEmail(email);
        if (existingUserOpt.isPresent()) {
            User user = existingUserOpt.get();
            // Bổ sung UUID khi Keycloak đã tự liên kết tài khoản trước đó.
            user.setKeycloakUuid(keycloakUuid);
            userRepository.save(user);
            return;
        }

        // Bước 4: Tạo hồ sơ khách hàng mới khi chưa có dữ liệu nội bộ.
        User newUser = new User();
        newUser.setId(keycloakUuid);
        newUser.setKeycloakUuid(keycloakUuid);
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setFullName(fullName.trim());
        newUser.setRole("CUSTOMER");
        
        userRepository.save(newUser);
    }
}
