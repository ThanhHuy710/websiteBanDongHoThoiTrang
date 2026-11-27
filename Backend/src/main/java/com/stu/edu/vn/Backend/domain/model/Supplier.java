package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//nhà cung cấp
public class Supplier {
    private String id;
    private String name;
    private String phoneNumber;
    private String email;
    private String address;
    private LocalDateTime deletedAt;

    public Supplier() {
    }

    public Supplier(String id, String name, String phoneNumber, String email, String address, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void validate() {
        if (this.name == null || this.name.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên nhà cung cấp không được để trống");
        if (this.name.length() > 150)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên không được vượt quá 150 ký tự");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}