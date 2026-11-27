package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransferTicket {
    private String id;
    private Warehouse sourceWarehouse;
    private Warehouse destinationWarehouse;
    private TransferStatus status;
    private User admin;
    private Order order;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    private List<TransferSerialDetail> details = new ArrayList<>();

    public TransferTicket() {}

    public TransferTicket(String id, Warehouse sourceWarehouse, Warehouse destinationWarehouse, 
                             TransferStatus status, User admin, Order order, LocalDateTime createdAt, LocalDateTime deletedAt,
                             List<TransferSerialDetail> details) {
        this.id = id;
        this.sourceWarehouse = sourceWarehouse;
        this.destinationWarehouse = destinationWarehouse;
        this.status = status;
        this.admin = admin;
        this.order = order;
        this.createdAt = createdAt;
        this.deletedAt = deletedAt;
        this.details = details != null ? details : new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTransferCode() { return id != null && id.length() >= 8 ? id.substring(0, 8).toUpperCase() : id; }

    public Warehouse getSourceWarehouse() { return sourceWarehouse; }
    public void setSourceWarehouse(Warehouse sourceWarehouse) { this.sourceWarehouse = sourceWarehouse; }

    public Warehouse getDestinationWarehouse() { return destinationWarehouse; }
    public void setDestinationWarehouse(Warehouse destinationWarehouse) { this.destinationWarehouse = destinationWarehouse; }

    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) { this.status = status; }

    public User getAdmin() { return admin; }
    public void setAdmin(User admin) { this.admin = admin; }
    public void setCreatedBy(String adminId) {
        if (adminId == null) {
            this.admin = null;
            return;
        }
        User adminReference = new User();
        adminReference.setId(adminId);
        this.admin = adminReference;
    }
    public String getSourceWarehouseId() {
        return sourceWarehouse != null ? sourceWarehouse.getId() : null;
    }
    public String getDestinationWarehouseId() {
        return destinationWarehouse != null ? destinationWarehouse.getId() : null;
    }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public List<TransferSerialDetail> getDetails() { return details; }
    public void setDetails(List<TransferSerialDetail> details) { this.details = details != null ? details : new ArrayList<>(); }

    public void validate() {
        if (this.sourceWarehouse == null || this.sourceWarehouse.getId() == null || this.sourceWarehouse.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Kho xuất không được để trống");
        if (this.destinationWarehouse == null || this.destinationWarehouse.getId() == null || this.destinationWarehouse.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Kho nhập không được để trống");
        if (this.admin == null || this.admin.getId() == null || this.admin.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Admin ID không được trống");
        if (this.status == null) throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                "Trạng thái không được để trống");
    }

    public void validateForCreate() {

        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
