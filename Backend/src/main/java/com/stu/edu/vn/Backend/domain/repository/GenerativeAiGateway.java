package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.ChatMessage;

import java.util.List;
import java.util.Optional;

public interface GenerativeAiGateway {

    Optional<String> generateResponse(String systemInstruction, List<ChatMessage> messages);
}
