package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//sản phẩm
public class Product {

    private String id;
    private String name;
    private Category category;
    private Brand brand;
    private WatchType watchType;
    private MovementType movementType;
    private DialShape dialShape;
    private Style style;
    private GlassMaterial glassMaterial;

    // thông số kĩ thuật
    private String waterResistance;
    private String dialSize;
    private String detailedDescription;
    private Integer warrantyMonths;

    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    private List<ProductVariant> variants = new ArrayList<>();

    public Product() {
    }

    public Product(String id, String name, Brand brand, WatchType watchType,
                   MovementType movementType, DialShape dialShape, Style style,
                   GlassMaterial glassMaterial, String waterResistance, String dialSize,
                   String detailedDescription, Integer warrantyMonths, LocalDateTime createdAt, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.watchType = watchType;
        this.movementType = movementType;
        this.dialShape = dialShape;
        this.style = style;
        this.glassMaterial = glassMaterial;
        this.waterResistance = waterResistance;
        this.dialSize = dialSize;
        this.detailedDescription = detailedDescription;
        this.warrantyMonths = warrantyMonths;
        this.createdAt = createdAt;
        this.deletedAt = deletedAt;
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getCategoryId() {
        return category != null ? category.getId() : null;
    }

    public void setCategoryId(String categoryId) {
        if (categoryId == null) {
            this.category = null;
            return;
        }
        Category categoryReference = new Category();
        categoryReference.setId(categoryId);
        this.category = categoryReference;
    }

    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }

    public WatchType getWatchType() { return watchType; }
    public void setWatchType(WatchType watchType) { this.watchType = watchType; }

    public MovementType getMovementType() { return movementType; }
    public void setMovementType(MovementType movementType) { this.movementType = movementType; }

    public DialShape getDialShape() { return dialShape; }
    public void setDialShape(DialShape dialShape) { this.dialShape = dialShape; }

    public Style getStyle() { return style; }
    public void setStyle(Style style) { this.style = style; }

    public GlassMaterial getGlassMaterial() { return glassMaterial; }
    public void setGlassMaterial(GlassMaterial glassMaterial) { this.glassMaterial = glassMaterial; }

    public String getWaterResistance() { return waterResistance; }
    public void setWaterResistance(String waterResistance) { this.waterResistance = waterResistance; }

    public String getDialSize() { return dialSize; }
    public void setDialSize(String dialSize) { this.dialSize = dialSize; }

    public String getDetailedDescription() { return detailedDescription; }
    public void setDetailedDescription(String detailedDescription) { this.detailedDescription = detailedDescription; }

    public Integer getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(Integer warrantyMonths) { this.warrantyMonths = warrantyMonths; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public List<ProductVariant> getVariants() { return variants; }
    public void setVariants(List<ProductVariant> variants) {
        this.variants = (variants != null) ? variants : new ArrayList<>();
    }

    public void validate() {
        if (this.name == null || this.name.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên sản phẩm không được để trống");
        }
        if (this.name.length() > 255) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên sản phẩm không được vượt quá 255 ký tự");
        }
        if (this.brand == null || this.brand.getId() == null || this.brand.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Thương hiệu không được để trống");
        if (this.watchType != null && (this.watchType.getId() == null || this.watchType.getId().trim().isEmpty()))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phân loại giới tính không được để trống");
        if (this.movementType != null && (this.movementType.getId() == null || this.movementType.getId().trim().isEmpty()))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Loại máy không được để trống");
        if (this.dialShape != null && (this.dialShape.getId() == null || this.dialShape.getId().trim().isEmpty()))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Kiểu mặt không được để trống");
        if (this.style != null && (this.style.getId() == null || this.style.getId().trim().isEmpty()))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phong cách không được để trống");
        if (this.glassMaterial != null && (this.glassMaterial.getId() == null || this.glassMaterial.getId().trim().isEmpty()))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Chất liệu kính không được để trống");
        if (this.waterResistance != null && this.waterResistance.length() > 50)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Độ chịu nước không hợp lệ");
        if (this.dialSize != null && this.dialSize.length() > 30)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Kích thước mặt không hợp lệ");
        if (this.warrantyMonths == null || this.warrantyMonths < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tháng bảo hành phải >= 0");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
