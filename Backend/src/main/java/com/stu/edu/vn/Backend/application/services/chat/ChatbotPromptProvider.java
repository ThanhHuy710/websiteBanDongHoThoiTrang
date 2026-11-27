package com.stu.edu.vn.Backend.application.services.chat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

// Nạp và cung cấp system prompt dùng chung cho chatbot tư vấn.
@Component
public class ChatbotPromptProvider {

    private final String systemPrompt;

    // Đọc nội dung prompt từ resource khi ứng dụng khởi động.
    public ChatbotPromptProvider(
            @Value("classpath:prompts/watchstore-assistant.md") Resource promptResource
    ) {
        try {
            this.systemPrompt = promptResource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load WatchStore chatbot prompt", exception);
        }
    }

    // Trả system prompt đã nạp cho mỗi phiên hội thoại.
    public String getSystemPrompt() {
        return systemPrompt;
    }
}
