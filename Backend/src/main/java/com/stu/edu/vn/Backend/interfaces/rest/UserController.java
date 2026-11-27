package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.auth.UserService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserUpdateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.user.UpdateRoleRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Users",
        description = "CRUD operations for user accounts. All responses are wrapped in a uniform ApiResponse<T> envelope."
)
@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Get all users with pagination",
            description = "Returns the list of active user accounts stored in the system with pagination."
    )
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResult<UserDetailResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<UserDetailResponse> result = userService.getAllUsers(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all users successfully.", result));
    }

    @Operation(
            summary = "Search users with filters",
            description = "Returns a paginated list of users matching search criteria."
    )
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResult<UserDetailResponse>>> searchAdvanced(
            @Parameter(description = "Search keyword (by username, full name or email)")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by active status")
            @RequestParam(required = false) java.util.List<Boolean> isActives,
            @Parameter(description = "Filter by roles")
            @RequestParam(required = false) java.util.List<String> roles,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<UserDetailResponse> result = userService.searchAdvanced(keyword, isActives, roles, page, size);
        return ResponseEntity.ok(ApiResponse.success("Search successful", result));
    }

    @Operation(
            summary = "Get user by ID",
            description = "Returns a single user identified by their UUID."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or #id == authentication.name")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getUserById(
            @Parameter(description = "UUID of the user to retrieve", required = true)
            @PathVariable String id) {
        UserDetailResponse response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully.", response));
    }

    @Operation(
            summary = "Update an existing user account",
            description = "Updates user account details by UUID."
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.name")
    public ResponseEntity<ApiResponse<UserDetailResponse>> updateUser(
            @Parameter(description = "UUID of the user to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UserUpdateRequest request) {
        UserDetailResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully.", response));
    }

    @Operation(
            summary = "Soft delete a user account",
            description = "Marks a user account as deleted by setting its deleted_at timestamp."
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @Parameter(description = "UUID of the user to delete", required = true)
            @PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully."));
    }

    @Operation(
            summary = "Update user role",
            description = "Updates user role in Keycloak and local database."
    )
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDetailResponse>> updateRole(
            @Parameter(description = "UUID of the user to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateRoleRequest request) {
        UserDetailResponse response = userService.updateRole(id, request.getRoleName());
        return ResponseEntity.ok(ApiResponse.success("User role updated successfully.", response));
    }
    @Operation(
            summary = "Lock or unlock a user account",
            description = "Toggles the lock status of a user account locally and in Keycloak."
    )
    @PutMapping("/{id}/lock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> lockUser(
            @Parameter(description = "UUID of the user to lock/unlock", required = true)
            @PathVariable String id) {
        userService.lockUser(id);
        return ResponseEntity.ok(ApiResponse.success("User lock status toggled successfully."));
    }
}
