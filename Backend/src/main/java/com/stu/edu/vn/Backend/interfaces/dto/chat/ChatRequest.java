package com.stu.edu.vn.Backend.interfaces.dto.chat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    @NotEmpty(message = "Hội thoại phải có ít nhất một tin nhắn")
    @Size(max = 16, message = "Hội thoại chỉ được gửi tối đa 16 tin nhắn")
    @Valid
    private List<MessageDto> messages;
}
