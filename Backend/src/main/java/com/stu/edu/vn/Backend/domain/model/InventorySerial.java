package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//số serial trong kho
public class InventorySerial {

    private String id;
    private ProductVariant variant;
    private Warehouse warehouse;
    private ImportTicket importTicket;
    private String serialNumber;
    private InventorySerialStatus lifeCycleStatus;
    private LocalDateTime deletedAt;
    private Long version;

    public InventorySerial() {
    }

    public InventorySerial(String id, ProductVariant variant, Warehouse warehouse, ImportTicket importTicket,
                           String serialNumber, InventorySerialStatus lifeCycleStatus, LocalDateTime deletedAt, Long version) {
        this.id = id;
        this.variant = variant;
        this.warehouse = warehouse;
        this.importTicket = importTicket;
        this.serialNumber = serialNumber;
        this.lifeCycleStatus = lifeCycleStatus;
        this.deletedAt = deletedAt;
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
    }

    public String getVariantId() {
        return variant != null ? variant.getId() : null;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public String getWarehouseId() {
        return warehouse != null ? warehouse.getId() : null;
    }

    public ImportTicket getImportTicket() {
        return importTicket;
    }

    public void setImportTicket(ImportTicket importTicket) {
        this.importTicket = importTicket;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public InventorySerialStatus getLifeCycleStatus() {
        return lifeCycleStatus;
    }

    public void setLifeCycleStatus(InventorySerialStatus lifeCycleStatus) {
        this.lifeCycleStatus = lifeCycleStatus;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }


    public void validate() {
        if (this.variant == null || this.variant.getId() == null || this.variant.getId().trim().isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Variant ID không được để trống");
        if (this.warehouse == null || this.warehouse.getId() == null || this.warehouse.getId().trim().isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Kho hàng không được để trống");
        if (this.serialNumber == null || this.serialNumber.trim().isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số Serial không được để trống");
        if (this.serialNumber.length() > 100) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số Serial quá dài");
        if (this.lifeCycleStatus == null) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Trạng thái vòng đời không được để trống");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
