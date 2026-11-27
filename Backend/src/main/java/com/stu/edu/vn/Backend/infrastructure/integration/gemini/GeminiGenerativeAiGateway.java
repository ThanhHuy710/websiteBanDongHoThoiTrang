package com.stu.edu.vn.Backend.infrastructure.integration.gemini;

import com.stu.edu.vn.Backend.domain.model.ChatMessage;
import com.stu.edu.vn.Backend.domain.repository.GenerativeAiGateway;
import com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto.GeminiContent;
import com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto.GeminiGenerationConfig;
import com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto.GeminiPart;
import com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto.GeminiRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto.GeminiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class GeminiGenerativeAiGateway implements GenerativeAiGateway {

    private static final double TEMPERATURE = 0.25D;
    private static final int MAX_OUTPUT_TOKENS = 512;

    private final GeminiClient geminiClient;
    private final String apiKey;

    public GeminiGenerativeAiGateway(
            GeminiClient geminiClient,
            @Value("${gemini.api-key:}") String apiKey
    ) {
        this.geminiClient = geminiClient;
        this.apiKey = apiKey;
    }

    @Override
    public Optional<String> generateResponse(
            String systemInstruction,
            List<ChatMessage> messages
    ) {
        if (apiKey == null || apiKey.isBlank()) {
            log.error("Gemini API key is not configured");
            return Optional.empty();
        }

        GeminiRequest request = GeminiRequest.builder()
                .systemInstruction(content(null, systemInstruction))
                .contents(messages.stream()
                        .map(message -> content(message.role(), message.text()))
                        .toList())
                .generationConfig(GeminiGenerationConfig.builder()
                        .temperature(TEMPERATURE)
                        .maxOutputTokens(MAX_OUTPUT_TOKENS)
                        .build())
                .build();

        try {
            return extractText(geminiClient.generateContent(apiKey, request));
        } catch (RuntimeException exception) {
            // Feign may include the query-string API key in exception messages.
            log.error("Gemini request failed with type={}", exception.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    private GeminiContent content(String role, String text) {
        return GeminiContent.builder()
                .role(role)
                .parts(List.of(GeminiPart.builder().text(text).build()))
                .build();
    }

    private Optional<String> extractText(GeminiResponse response) {
        if (response == null || response.getCandidates() == null
                || response.getCandidates().isEmpty()) {
            return Optional.empty();
        }

        GeminiContent content = response.getCandidates().getFirst().getContent();
        if (content == null || content.getParts() == null || content.getParts().isEmpty()) {
            return Optional.empty();
        }

        String text = content.getParts().getFirst().getText();
        return text == null || text.isBlank()
                ? Optional.empty()
                : Optional.of(text.trim());
    }
}
