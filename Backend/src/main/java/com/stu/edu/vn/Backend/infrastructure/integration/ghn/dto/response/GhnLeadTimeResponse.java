package com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class GhnLeadTimeResponse {
    
    private Integer code;
    private String message;
    @JsonProperty("code_message")
    private String codeMessage;
    private Data data;

    @lombok.Data
    public static class Data {
        @JsonProperty("leadtime")
        private Long leadtime; // timestamp

        @JsonProperty("order_date")
        private Long orderDate; // timestamp
    }
}
