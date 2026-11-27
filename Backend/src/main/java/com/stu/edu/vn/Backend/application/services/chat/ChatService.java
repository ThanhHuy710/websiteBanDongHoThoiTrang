package com.stu.edu.vn.Backend.application.services.chat;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.ChatMessage;
import com.stu.edu.vn.Backend.domain.repository.GenerativeAiGateway;
import com.stu.edu.vn.Backend.interfaces.dto.chat.ChatRequest;
import com.stu.edu.vn.Backend.interfaces.dto.chat.ChatResponse;
import com.stu.edu.vn.Backend.interfaces.dto.chat.MessageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Chuẩn hóa lịch sử hội thoại và gửi yêu cầu tư vấn tới cổng AI.
@Service
@RequiredArgsConstructor
public class ChatService {

    static final int MAX_HISTORY_MESSAGES = 12;
    static final int MAX_HISTORY_CHARACTERS = 8_000;

    private static final String UNAVAILABLE_MESSAGE =
            "Xin lỗi Quý khách, trợ lý AI đang tạm thời gián đoạn. "
                    + "Quý khách vui lòng thử lại sau ít phút ạ.";

    private final GenerativeAiGateway generativeAiGateway;
    private final ChatbotPromptProvider promptProvider;

    // Ghép system prompt, lịch sử và câu hỏi để nhận phản hồi chatbot.
    public ChatResponse chat(ChatRequest request) {
        List<ChatMessage> messages = normalizeHistory(request);
        String responseText = generativeAiGateway.generateResponse(
                        promptProvider.getSystemPrompt(),
                        messages
                )
                .orElse(UNAVAILABLE_MESSAGE);

        return ChatResponse.builder().text(responseText).build();
    }

    // Lọc và giới hạn lịch sử hợp lệ trước khi gửi sang AI.
    private List<ChatMessage> normalizeHistory(ChatRequest request) {
        if (request == null || request.getMessages() == null
                || request.getMessages().isEmpty()) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "Hội thoại phải có ít nhất một tin nhắn."
            );
        }

        List<MessageDto> source = request.getMessages();
        MessageDto latest = source.getLast();
        if (latest == null || !"user".equals(latest.getRole())) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "Tin nhắn cuối cùng phải được gửi bởi người dùng."
            );
        }

        List<ChatMessage> selected = new ArrayList<>();
        int totalCharacters = 0;

        // Duyệt ngược để ưu tiên các tin nhắn gần nhất trong giới hạn ngữ cảnh.
        for (int index = source.size() - 1;
             index >= 0 && selected.size() < MAX_HISTORY_MESSAGES;
             index--) {
            MessageDto message = source.get(index);
            if (message == null || message.getText() == null
                    || message.getText().isBlank()) {
                continue;
            }

            String role = normalizeRole(message.getRole());
            String text = message.getText().trim();
            if (!selected.isEmpty()
                    && totalCharacters + text.length() > MAX_HISTORY_CHARACTERS) {
                break;
            }

            selected.add(new ChatMessage(role, text));
            totalCharacters += text.length();
        }

        Collections.reverse(selected);
        return List.copyOf(selected);
    }

    // Chỉ chấp nhận vai trò hội thoại mà AI hỗ trợ.
    private String normalizeRole(String role) {
        if ("user".equals(role) || "model".equals(role)) {
            return role;
        }
        throw new BusinessException(
                ErrorCode.INVALID_REQUEST,
                "Vai trò tin nhắn không hợp lệ."
        );
    }
}
