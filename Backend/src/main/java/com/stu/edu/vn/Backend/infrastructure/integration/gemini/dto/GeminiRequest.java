package com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeminiRequest {
    private GeminiContent systemInstruction;
    private List<GeminiContent> contents;
    private GeminiGenerationConfig generationConfig;
}
