package com.stu.edu.vn.Backend.infrastructure.integration.identity.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
//chưa cần dùng đến
public class TokenExchangeParam {
    
    String grant_type;    // Loại quyền/phương thức cấp phép "password" khi ,"client_credentials","refresh_token".
    String client_id;
    String client_secret;
    String scope;         //"openid" để lấy ID Token, "offline_access" để cấp Refresh Token.

}
