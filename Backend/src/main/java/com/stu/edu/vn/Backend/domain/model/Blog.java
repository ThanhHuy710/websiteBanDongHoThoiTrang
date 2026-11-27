package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//bài báo
public class Blog {
    private String id;
    private String title;
    private String slug;
    private String content;
    private String thumbnail;
    private User user;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    public Blog() {
    }

    public Blog(LocalDateTime deletedAt, String id, String title, String slug, String content, String thumbnail, User user, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.deletedAt = deletedAt;
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.content = content;
        this.thumbnail = thumbnail;
        this.user = user;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void validate() {
        if (this.title == null || this.title.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tiêu đề không được để trống");
        if (this.title.length() > 255)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tiêu đề không vượt quá 255 ký tự");
        if (this.slug == null || this.slug.trim().isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Slug không được để trống");
        if (this.slug.length() > 255)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Slug không vượt quá 255 ký tự");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}