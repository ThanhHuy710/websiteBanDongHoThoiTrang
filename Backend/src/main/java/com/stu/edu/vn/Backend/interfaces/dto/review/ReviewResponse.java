package com.stu.edu.vn.Backend.interfaces.dto.review;

import com.stu.edu.vn.Backend.interfaces.dto.product.ProductVariantResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewResponse {
    private String id;
    private UserResponse user;
    private ProductVariantResponse variant;
    private Integer ratingStars;
    private String commentContent;
    private LocalDateTime createdAt;
}
