package com.stu.edu.vn.Backend.infrastructure.integration.ghn.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ghn")
public class GhnProperties {
    private String url;
    private String token;
    private String shopId;
    private String clientId;
}
