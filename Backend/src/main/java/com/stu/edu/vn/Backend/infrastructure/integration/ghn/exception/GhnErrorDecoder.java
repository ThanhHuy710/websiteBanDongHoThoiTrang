package com.stu.edu.vn.Backend.infrastructure.integration.ghn.exception;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import feign.Response;
import feign.codec.ErrorDecoder;
import feign.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public class GhnErrorDecoder implements ErrorDecoder {
    
    private final ErrorDecoder defaultErrorDecoder = new Default();
    private static final Logger logger = LoggerFactory.getLogger(GhnErrorDecoder.class);

    @Override
    public Exception decode(String methodKey, Response response) {
        String body = "";
        try {
            if (response.body() != null) {
                body = Util.toString(response.body().asReader(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            logger.error("Failed to read GHN response body", e);
        }

        logger.error("GHN API Error: [{}] {} - Reason: {} - Body: {}", response.status(), methodKey, response.reason(), body);
        
        if (response.status() >= 400 && response.status() <= 599) {
            return new BusinessException(ErrorCode.GHN_INTEGRATION_ERROR);
        }
        
        return defaultErrorDecoder.decode(methodKey, response);
    }
}
