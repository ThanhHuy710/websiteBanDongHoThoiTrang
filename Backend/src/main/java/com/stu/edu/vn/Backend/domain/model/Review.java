package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//đánh giá
public class Review {

    private String id;
    private User user;
    private ProductVariant variant;
    private Integer ratingStars;
    private String commentContent;
    private String productName;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    public Review() {
    }

    public Review(String id, User user, ProductVariant variant, Integer ratingStars, String commentContent, String productName, LocalDateTime createdAt, LocalDateTime deletedAt) {
        this.id = id;
        this.user = user;
        this.variant = variant;
        this.ratingStars = ratingStars;
        this.commentContent = commentContent;
        this.productName = productName;
        this.createdAt = createdAt;
        this.deletedAt = deletedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
    }

    public Integer getRatingStars() {
        return ratingStars;
    }

    public void setRatingStars(Integer ratingStars) {
        this.ratingStars = ratingStars;
    }

    public String getCommentContent() {
        return commentContent;
    }

    public void setCommentContent(String commentContent) {
        this.commentContent = commentContent;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void validate() {
        if (this.user == null || this.user.getId() == null || this.user.getId().trim().isEmpty()) 
        throw new BusinessException(ErrorCode.VALIDATION_ERROR, "User ID không được để trống");
        if (this.variant == null || this.variant.getId() == null || this.variant.getId().trim().isEmpty()) 
        throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Variant ID không được để trống");
        if (this.ratingStars == null || this.ratingStars < 1 || this.ratingStars > 5) 
        throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Đánh giá sao phải từ 1 đến 5");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}