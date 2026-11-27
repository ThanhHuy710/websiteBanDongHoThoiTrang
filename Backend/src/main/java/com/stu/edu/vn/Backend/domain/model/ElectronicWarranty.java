package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;


import java.time.LocalDate;
import java.time.LocalDateTime;

//bảo hành điện tử
public class ElectronicWarranty {

    private String id;
    private User buyerUser;
    private InventorySerial serial;
    private LocalDate activationDate;
    private LocalDate expirationDate;
    private LocalDateTime deletedAt;

    public ElectronicWarranty(String id, User buyerUser, InventorySerial serial, LocalDate activationDate, LocalDate expirationDate, LocalDateTime deletedAt) {
        this.id = id;
        this.buyerUser = buyerUser;
        this.serial = serial;
        this.activationDate = activationDate;
        this.expirationDate = expirationDate;
        this.deletedAt = deletedAt;
    }

    public ElectronicWarranty() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public LocalDate getActivationDate() {
        return activationDate;
    }

    public void setActivationDate(LocalDate activationDate) {
        this.activationDate = activationDate;
    }

    public InventorySerial getSerial() {
        return serial;
    }

    public void setSerial(InventorySerial serial) {
        this.serial = serial;
    }

    public String getSerialId() {
        return serial != null ? serial.getId() : null;
    }

    public void setSerialId(String serialId) {
        if (serialId == null) {
            this.serial = null;
            return;
        }
        InventorySerial serialReference = new InventorySerial();
        serialReference.setId(serialId);
        this.serial = serialReference;
    }

    public User getBuyerUser() {
        return buyerUser;
    }

    public void setBuyerUser(User buyerUser) {
        this.buyerUser = buyerUser;
    }

    public String getBuyerUserId() {
        return buyerUser != null ? buyerUser.getId() : null;
    }

    public void setBuyerUserId(String buyerUserId) {
        if (buyerUserId == null) {
            this.buyerUser = null;
            return;
        }
        User buyerReference = new User();
        buyerReference.setId(buyerUserId);
        this.buyerUser = buyerReference;
    }

    public void validate() {
        if (this.buyerUser == null || this.buyerUser.getId() == null || this.buyerUser.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Người mua không được trống");
        if (this.serial == null || this.serial.getId() == null || this.serial.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Serial ID không được trống");
        if (this.activationDate == null)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ngày kích hoạt không được trống");
        if (this.expirationDate == null)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ngày hết hạn không được trống");
        if (this.activationDate.isAfter(this.expirationDate))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ngày hết hạn phải sau ngày kích hoạt");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
