package com.stu.edu.vn.Backend.infrastructure.integration.identity.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;
/**
 * DTO (Data Transfer Object) này đại diện cho cấu trúc dữ liệu của một "Vai trò" (Role)
 * khi giao tiếp với API của Keycloak. Nó được sử dụng để lấy thông tin vai trò
 * hoặc để gán vai trò cho một người dùng.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleRepresentation {
    String id; // ID duy nhất của vai trò trong Keycloak.
    String name; // Tên của vai trò (ví dụ: "admin", "user").
    String description; // Mô tả chi tiết về vai trò.

    // Cờ (flag) cho biết đây có phải là vai trò tổng hợp (composite role) hay không.
    // Một vai trò tổng hợp có thể chứa các vai trò con khác.
    Boolean composite;
    Boolean clientRole;   // Cờ cho biết đây là vai trò của một client (ứng dụng) cụ thể hay là vai trò của toàn realm.
    String containerId;   // ID của "container" chứa vai trò này, thường là ID của realm hoặc client.
}
