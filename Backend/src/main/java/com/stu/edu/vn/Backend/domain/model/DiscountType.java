package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//kiểu của mã giảm giá
public class DiscountType {
    private String id;
    private String code;
    private String name;
    private LocalDateTime deletedAt;

    public DiscountType() {
    }

    public DiscountType(String id, String code, String name, LocalDateTime deletedAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.deletedAt = deletedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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
        if (this.code == null || this.code.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã loại không được để trống");
        if (this.code.length() > 50)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã loại quá dài");
        if (this.name == null || this.name.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên loại không được để trống");
        if (this.name.length() > 255)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên quá dài");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}