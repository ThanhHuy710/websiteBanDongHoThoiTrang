package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

public class Category {

    private String id;
    private String name;
    private String parentId;
    private LocalDateTime deletedAt;

    public Category() {
    }

    public Category(String id, String name, String parentId, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.parentId = parentId;
        this.deletedAt = deletedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void validate() {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên danh mục không được để trống.");
        }
        if (name.length() > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên danh mục không vượt quá 100 ký tự.");
        }
    }
}
