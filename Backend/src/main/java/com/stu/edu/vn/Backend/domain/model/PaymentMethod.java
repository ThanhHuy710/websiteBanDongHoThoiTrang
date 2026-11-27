package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//phương thức thanh toán
public class PaymentMethod {

    private String id;
    private String name;
    private LocalDateTime deletedAt;

    public PaymentMethod() {
    }

    public PaymentMethod(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public PaymentMethod(String id, String name, LocalDateTime deletedAt) {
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
        if (this.name == null || this.name.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên phương thức thanh toán không được trống");
        if (this.name.length() > 50)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên không quá 50 ký tự");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
