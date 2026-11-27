package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//Quốc gia
public class Origin {

    private String id;

    private String countryName;


    private LocalDateTime deletedAt;

    public Origin() {
    }

    public Origin(String id, String countryName) {
        this.id = id;
        this.countryName = countryName;
    }

    public Origin(String id, String countryName, LocalDateTime deletedAt) {
        this.id = id;
        this.countryName = countryName;
        this.deletedAt = deletedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getName() {
        return countryName;
    }

    public void setName(String name) {
        this.countryName = name;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }


    public void validate() {
        if (this.countryName == null || this.countryName.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên quốc gia không được để trống");
        }
        if (this.countryName.length() > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên quốc gia không được vượt quá 100 ký tự");
        }
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
