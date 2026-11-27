package com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeminiGenerationConfig {
    private Double temperature;
    private Integer maxOutputTokens;
}
