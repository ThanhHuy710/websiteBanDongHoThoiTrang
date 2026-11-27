package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.interfaces.dto.moderation.AiModerationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

// Kết nối microservice AI để kiểm duyệt nội dung đánh giá trước khi lưu.
@Service
public class AiModerationService {

    private static final Logger log = LoggerFactory.getLogger(AiModerationService.class);

    private final RestTemplate restTemplate;
    private final String moderationEndpoint;

    // Khởi tạo HTTP client với thời gian chờ và địa chỉ kiểm duyệt cấu hình sẵn.
    public AiModerationService(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${ai-moderation.url:http://localhost:5000}") String baseUrl,
            @Value("${ai-moderation.connect-timeout:1s}") Duration connectTimeout,
            @Value("${ai-moderation.read-timeout:2s}") Duration readTimeout) {
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(connectTimeout)
                .setReadTimeout(readTimeout)
                .build();
        this.moderationEndpoint = normalizeBaseUrl(baseUrl) + "/api/moderate";
    }

    // Kiểm tra nội dung có vi phạm và cho phép tiếp tục nếu AI tạm ngừng.
    public boolean isCommentToxic(String content) {
        if (content == null || content.isBlank()) {
            return false;
        }

        // Gọi microservice AI và đọc cờ nội dung độc hại.
        try {
            AiModerationResponse response = restTemplate.postForObject(
                    moderationEndpoint,
                    new AiModerationRequest(content),
                    AiModerationResponse.class
            );
            return response != null && response.isToxic();
        // Không làm gián đoạn luồng đánh giá khi dịch vụ AI không khả dụng.
        } catch (RestClientException | IllegalArgumentException exception) {
            log.warn(
                    "[AI_MODERATION_UNAVAILABLE] Moderation service could not be reached; allowing review submission. Cause: {}",
                    exception.getClass().getSimpleName()
            );
            return false;
        }
    }

    // Chuẩn hóa base URL để ghép endpoint không bị lặp dấu gạch chéo.
    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "http://localhost:5000";
        }
        return baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
    }

    // Đóng gói nội dung theo contract của microservice AI.
    private record AiModerationRequest(String text) {
    }
}
