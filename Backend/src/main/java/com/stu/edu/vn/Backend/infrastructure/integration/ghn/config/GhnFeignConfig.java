package com.stu.edu.vn.Backend.infrastructure.integration.ghn.config;

import com.stu.edu.vn.Backend.infrastructure.integration.ghn.exception.GhnErrorDecoder;
import feign.RequestInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class GhnFeignConfig {

    private static final Logger logger = LoggerFactory.getLogger(GhnFeignConfig.class);

    @Value("${ghn.token}")
    private String ghnToken;

    @Value("${ghn.shop-id}")
    private String ghnShopId;

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            logger.info("GHN Interceptor injecting Token: {} and ShopId: {}", ghnToken, ghnShopId);
            requestTemplate.header("Token", ghnToken);
            requestTemplate.header("ShopId", ghnShopId);
            requestTemplate.header("Content-Type", "application/json");
        };
    }

    @Bean
    public GhnErrorDecoder ghnErrorDecoder() {
        return new GhnErrorDecoder();
    }
}
