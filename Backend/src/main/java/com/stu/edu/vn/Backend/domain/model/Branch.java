package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//chi nhánh
public class Branch {

    private String id;
    private String name;
    private String phoneNumber;
    private Warehouse warehouse;
    private String detailedAddress;
    private Double lat;
    private Double lng;
    private Integer fromDistrictId;
    private String fromWardCode;
    private LocalDateTime deletedAt;

    public Branch() {
    }

    public Branch(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public Branch(String id, String name, Warehouse warehouse) {
        this.id = id;
        this.name = name;
        this.warehouse = warehouse;
    }

    public Branch(String id, String name, Warehouse warehouse, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.warehouse = warehouse;
        this.deletedAt = deletedAt;
    }

    public Branch(String id, String name, String phoneNumber, 
                  Warehouse warehouse, String detailedAddress, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.warehouse = warehouse;
        this.detailedAddress = detailedAddress;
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

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public String getWarehouseId() {
        return warehouse != null ? warehouse.getId() : null;
    }

    public void setWarehouseId(String warehouseId) {
        if (warehouseId == null) {
            this.warehouse = null;
            return;
        }
        Warehouse warehouseReference = new Warehouse();
        warehouseReference.setId(warehouseId);
        this.warehouse = warehouseReference;
    }

    public String getDetailedAddress() {
        return detailedAddress;
    }

    public void setDetailedAddress(String detailedAddress) {
        this.detailedAddress = detailedAddress;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLng() {
        return lng;
    }

    public void setLng(Double lng) {
        this.lng = lng;
    }

    public Integer getFromDistrictId() {
        return fromDistrictId;
    }

    public void setFromDistrictId(Integer fromDistrictId) {
        this.fromDistrictId = fromDistrictId;
    }

    public String getFromWardCode() {
        return fromWardCode;
    }

    public void setFromWardCode(String fromWardCode) {
        this.fromWardCode = fromWardCode;
    }


    public void validate() {
        if (this.name == null || this.name.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên chi nhánh không được để trống");
        if (this.name.length() > 150)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên chi nhánh không vượt quá 150 ký tự");
        if (this.warehouse == null || this.warehouse.getId() == null || this.warehouse.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "ID Kho không được để trống");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
