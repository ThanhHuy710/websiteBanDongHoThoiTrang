package com.stu.edu.vn.Backend.infrastructure.integration.identity.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreationParam {
    String username;
    boolean enabled;
    String email;
    boolean emailVerified;
    String firstName;
    String lastName;

    // Danh sách thông tin xác thực,
    List<Credential> credentials;
    List<String> requiredActions;
}
