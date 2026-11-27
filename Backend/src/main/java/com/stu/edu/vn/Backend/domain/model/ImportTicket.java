package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//phiếu nhập
public class ImportTicket {

    private String id;
    private Supplier supplier;
    private Warehouse receivingWarehouse;
    private User admin;
    private BigDecimal totalAmount;
    private LocalDateTime importDate;
    private String note;
    private LocalDateTime deletedAt;
    private List<ImportTicketDetail> details = new ArrayList<>();

    public ImportTicket() {
    }

    public ImportTicket(String id, Supplier supplier, Warehouse receivingWarehouse, User admin,
                        BigDecimal totalAmount, LocalDateTime importDate, String note,
                        LocalDateTime deletedAt, List<ImportTicketDetail> details) {
        this.id = id;
        this.supplier = supplier;
        this.receivingWarehouse = receivingWarehouse;
        this.admin = admin;
        this.totalAmount = totalAmount;
        this.importDate = importDate;
        this.note = note;
        this.deletedAt = deletedAt;
        this.details = details != null ? details : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public String getSupplierId() {
        return supplier != null ? supplier.getId() : null;
    }

    public void setSupplierId(String supplierId) {
        if (supplierId == null) {
            this.supplier = null;
            return;
        }
        Supplier supplierReference = new Supplier();
        supplierReference.setId(supplierId);
        this.supplier = supplierReference;
    }

    public Warehouse getReceivingWarehouse() {
        return receivingWarehouse;
    }

    public void setReceivingWarehouse(Warehouse receivingWarehouse) {
        this.receivingWarehouse = receivingWarehouse;
    }

    public String getReceivingWarehouseId() {
        return receivingWarehouse != null ? receivingWarehouse.getId() : null;
    }

    public void setReceivingWarehouseId(String receivingWarehouseId) {
        if (receivingWarehouseId == null) {
            this.receivingWarehouse = null;
            return;
        }
        Warehouse warehouseReference = new Warehouse();
        warehouseReference.setId(receivingWarehouseId);
        this.receivingWarehouse = warehouseReference;
    }

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
    }

    public String getAdminId() {
        return admin != null ? admin.getId() : null;
    }

    public void setAdminId(String adminId) {
        if (adminId == null) {
            this.admin = null;
            return;
        }
        User adminReference = new User();
        adminReference.setId(adminId);
        this.admin = adminReference;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getImportDate() {
        return importDate;
    }

    public void setImportDate(LocalDateTime importDate) {
        this.importDate = importDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public List<ImportTicketDetail> getDetails() {
        return details;
    }

    public void setDetails(List<ImportTicketDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }


    public void validate() {
        if (this.supplier == null || this.supplier.getId() == null || this.supplier.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Nhà cung cấp không được để trống");
        if (this.receivingWarehouse == null || this.receivingWarehouse.getId() == null || this.receivingWarehouse.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Kho nhận hàng không được để trống");
        if (this.admin == null || this.admin.getId() == null || this.admin.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Admin ID không được để trống");
        if (this.totalAmount == null || this.totalAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tổng tiền không hợp lệ");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
