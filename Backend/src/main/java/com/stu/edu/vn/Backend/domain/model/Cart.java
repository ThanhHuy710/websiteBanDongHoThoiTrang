package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//giỏ hàng
public class Cart {

    private String id;
    private User user;
    private LocalDateTime deletedAt;
    private List<CartDetail> details = new ArrayList<>();

    public Cart() {
    }

    public Cart(String id, User user) {
        this.id = id;
        this.user = user;
    }

    public Cart(String id, User user, LocalDateTime deletedAt) {
        this.id = id;
        this.user = user;
        this.deletedAt = deletedAt;
    }

    public Cart(String id, User user, LocalDateTime deletedAt, List<CartDetail> details) {
        this.id = id;
        this.user = user;
        this.deletedAt = deletedAt;
        this.details = details;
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

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public List<CartDetail> getDetails() {
        return details;
    }

    public void setDetails(List<CartDetail> details) {
        this.details = details;
    }


    public void validate() {
        if (this.user == null || this.user.getId() == null || this.user.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "User ID không được để trống");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}