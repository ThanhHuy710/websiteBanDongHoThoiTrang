package com.stu.edu.vn.Backend.interfaces.dto.moderation;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AiModerationResponse {

    @JsonProperty("is_toxic")
    private boolean toxic;

    private String message;
}
