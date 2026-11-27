package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//thương hiệu
public class Brand {

    private String id;
    private String name;
    private String slug;
    private Origin origin;
    private LocalDateTime deletedAt;

    public Brand() {
    }

    public Brand(String id, String name, String slug, Origin origin) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.origin = origin;
    }

    public Brand(String id, String name, String slug, Origin origin, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.origin = origin;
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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public Origin getOrigin() {
        return origin;
    }

    public void setOrigin(Origin origin) {
        this.origin = origin;
    }

    public String getOriginId() {
        return origin != null ? origin.getId() : null;
    }

    public void setOriginId(String originId) {
        if (originId == null) {
            this.origin = null;
            return;
        }
        Origin originReference = new Origin();
        originReference.setId(originId);
        this.origin = originReference;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }


    public void validate() {
        if (this.name == null || this.name.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên thương hiệu không được để trống");
        }
        if (this.name.length() > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên thương hiệu không được vượt quá 100 ký tự");
        }
        if (this.slug == null || this.slug.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Slug không được để trống");
        }
        if (this.slug.length() > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Slug không được vượt quá 100 ký tự");
        }
        if (this.origin == null || this.origin.getId() == null || this.origin.getId().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Xuất xứ không được để trống");
        }
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
