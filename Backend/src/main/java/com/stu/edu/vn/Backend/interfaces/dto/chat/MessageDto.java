package com.stu.edu.vn.Backend.interfaces.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {

    @NotBlank(message = "Vai trò tin nhắn không được để trống")
    @Pattern(regexp = "user|model", message = "Vai trò tin nhắn chỉ có thể là user hoặc model")
    private String role;

    @NotBlank(message = "Nội dung tin nhắn không được để trống")
    @Size(max = 1500, message = "Nội dung tin nhắn không được vượt quá 1500 ký tự")
    private String text;
}
