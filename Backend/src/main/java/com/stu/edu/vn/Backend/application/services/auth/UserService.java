package com.stu.edu.vn.Backend.application.services.auth;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.domain.service.UserDomainService;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserUpdateRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.IdentityClient;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.RoleRepresentation;

/**
 * Service xử lý các use case cho Người dùng (Users).
 */
// Quản lý hồ sơ, vai trò và trạng thái hoạt động của người dùng.
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final UserDomainService userDomainService;
    private final UserMapper userMapper;
    private final IdentityClient identityClient;
    private final AuthService authService;

    // Lấy toàn bộ người dùng theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<UserDetailResponse> getAllUsers(int page, int size) {
        PageResult<User> userPage = userRepository.findAll(page, size);
        return userMapper.listDomainToDetailResponse(userPage);
    }

    // Tìm người dùng theo từ khóa, vai trò và trạng thái hoạt động.
    @Transactional(readOnly = true)
    public PageResult<UserDetailResponse> searchAdvanced(String keyword, List<Boolean> isActives, List<String> roles, int page, int size) {
        PageResult<User> userPage = userRepository.searchAdvanced(keyword, isActives, roles, page, size);
        return userMapper.listDomainToDetailResponse(userPage);
    }

    // Lấy thông tin chi tiết một người dùng.
    @Transactional(readOnly = true)
    public UserDetailResponse getUserById(String id) {
        User user = findUserOrThrow(id);
        return userMapper.domainToDetailResponse(user);
    }

    // Luồng tạo tài khoản được thực hiện tập trung tại AuthService.

    // Đồng bộ vai trò người dùng giữa Keycloak và dữ liệu nội bộ.
    @Transactional
    public UserDetailResponse updateRole(String id, String newRoleName) {
        User user = findUserOrThrow(id);
        String token = authService.getAdminToken();

        List<RoleRepresentation> currentRoles = identityClient.getUserRoles("Bearer " + token, user.getKeycloakUuid());
        boolean isAdmin = currentRoles.stream().anyMatch(role -> "ADMIN".equals(role.getName()));
        // Không cho thay đổi vai trò của tài khoản quản trị hiện hữu.
        if (isAdmin) {
            throw new BusinessException(ErrorCode.CANNOT_UPDATE_ADMIN_ROLE);
        }

        // Xóa các vai trò nghiệp vụ cũ trước khi gán vai trò mới.
        List<RoleRepresentation> rolesToRemove = currentRoles.stream()
                .filter(r -> List.of("CUSTOMER", "STAFF", "USER").contains(r.getName().toUpperCase()))
                .filter(r -> !r.getName().equalsIgnoreCase(newRoleName))
                .toList();
        
        // Chỉ gọi Keycloak khi thực sự có vai trò cần gỡ.
        if (!rolesToRemove.isEmpty()) {
            identityClient.removeRole(
                    "Bearer " + token,
                    user.getKeycloakUuid(),
                    rolesToRemove
            );
        }

        RoleRepresentation newRole = identityClient.getRoleByName("Bearer " + token, newRoleName);

        identityClient.assignRole(
                "Bearer " + token,
                user.getKeycloakUuid(),
                List.of(newRole)
        );

        user.setRole(newRole.getName());
        User savedUser = userRepository.save(user);

        return userMapper.domainToDetailResponse(savedUser);
    }

    // Cập nhật hồ sơ người dùng sau khi kiểm tra dữ liệu liên quan.
    @Transactional
    public UserDetailResponse updateUser(String id, UserUpdateRequest request) {
        User existingUser = findUserOrThrow(id);

        // Chỉ chấp nhận chi nhánh đang tồn tại khi request có branchId.
        if (request.getBranchId() != null && !request.getBranchId().isBlank()) {
                // Từ chối cập nhật nếu chi nhánh không tồn tại.
                if (!branchRepository.existsById(request.getBranchId())) {
                throw new BusinessException(ErrorCode.BRANCH_NOT_FOUND);
            }
        }

        User updatedUser = new User();
        userMapper.updateDomainFromRequest(request, updatedUser);

        // Kiểm tra email và username không xung đột với tài khoản khác.
        userDomainService.validateForUpdate(existingUser, updatedUser);

        // Sao chép các trường hồ sơ được phép cập nhật.
        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
        existingUser.setAvatarUrl(updatedUser.getAvatarUrl());
        existingUser.setGender(updatedUser.getGender());
        existingUser.setDateOfBirth(updatedUser.getDateOfBirth());
        existingUser.setToProvinceId(updatedUser.getToProvinceId());
        existingUser.setToDistrictId(updatedUser.getToDistrictId());
        existingUser.setToWardCode(updatedUser.getToWardCode());
        existingUser.setDetailedAddress(updatedUser.getDetailedAddress());

        existingUser.setBranch(updatedUser.getBranch());

        // Chỉ thay UUID Keycloak khi request cung cấp giá trị hợp lệ.
        if (request.getKeycloakUuid() != null && !request.getKeycloakUuid().isBlank()) {
            existingUser.setKeycloakUuid(request.getKeycloakUuid());
        }

        User savedUser = userRepository.save(existingUser);

        return userMapper.domainToDetailResponse(savedUser);
    }

    // Xóa mềm hồ sơ người dùng khỏi hệ thống.
    @Transactional
    public void deleteUser(String id) {
        findUserOrThrow(id);
        userRepository.softDeleteById(id);
    }

    // Khóa hoặc mở khóa đồng thời trên dữ liệu nội bộ và Keycloak.
    @Transactional
    public void lockUser(String id) {
        User user = findUserOrThrow(id);
        
        // Đảo trạng thái hoạt động của hồ sơ nội bộ.
        boolean newStatus = user.getIsActive() == null || !user.getIsActive();
        user.setIsActive(newStatus);
        userRepository.save(user);

        // Đồng bộ trạng thái enabled tương ứng sang Keycloak.
        String token = authService.getAdminToken();
        com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.UserCreationParam keycloakUser = 
            identityClient.getUser("Bearer " + token, user.getKeycloakUuid());
        keycloakUser.setEnabled(newStatus);
        identityClient.updateUser("Bearer " + token, user.getKeycloakUuid(), keycloakUser);
    }

    // Cập nhật ảnh đại diện và trả URL cũ để hỗ trợ dọn tệp.
    @Transactional
    public String updateAvatarUrl(String id, String avatarUrl) {
        User user = findUserOrThrow(id);
        String oldUrl = user.getAvatarUrl();
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);
        return oldUrl;
    }

    // Tìm người dùng theo ID nội bộ hoặc Keycloak UUID.
    private User findUserOrThrow(String id) {
        return userRepository.findById(id)
                .orElseGet(() -> userRepository.findByKeycloakUuid(id)
                        .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED)));
    }
}
