package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//Chất liệu mặt kính
public class GlassMaterial {

    private String id;
    private String name;
    private LocalDateTime deletedAt;

    public GlassMaterial() {
    }

    public GlassMaterial(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public GlassMaterial(String id, String name, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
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

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }


    public void validate() {
        if (this.name == null || this.name.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên không được để trống");
        }
        if (this.name.length() > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên không được vượt quá 100 ký tự");
        }
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}