package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

public class TransferSerialDetail {
    private String id;
    private TransferTicket transferTicket;
    private InventorySerial serial;

    private LocalDateTime deletedAt;

    public TransferSerialDetail() {}

    public TransferSerialDetail(String id, TransferTicket transferTicket, InventorySerial serial, LocalDateTime deletedAt) {
        this.id = id;
        this.transferTicket = transferTicket;
        this.serial = serial;
        this.deletedAt = deletedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public TransferTicket getTransferTicket() { return transferTicket; }
    public void setTransferTicket(TransferTicket transferTicket) { this.transferTicket = transferTicket; }
    public void setTransfer(TransferTicket transferTicket) { this.transferTicket = transferTicket; }

    public InventorySerial getSerial() { return serial; }
    public void setSerial(InventorySerial serial) { this.serial = serial; }
    public String getSerialId() { return serial != null ? serial.getId() : null; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public void validate() {
        if (this.transferTicket == null || this.transferTicket.getId() == null || this.transferTicket.getId().trim().isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Transfer Ticket ID không được để trống");
        if (this.serial == null || this.serial.getId() == null || this.serial.getId().trim().isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Serial ID không được để trống");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
