package com.stu.edu.vn.Backend.infrastructure.integration.gemini;

import com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto.GeminiRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.gemini.dto.GeminiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "gemini-client", url = "https://generativelanguage.googleapis.com")
public interface GeminiClient {

    @PostMapping(value = "/v1beta/models/gemini-3.5-flash-lite:generateContent", consumes = MediaType.APPLICATION_JSON_VALUE)
    GeminiResponse generateContent(
            @RequestParam("key") String apiKey,
            @RequestBody GeminiRequest request
    );
}
