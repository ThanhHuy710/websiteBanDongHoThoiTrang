package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//biến thể sản phẩm
public class ProductVariant {

    private String id;
    private Product product;

    private String sku;

    private StrapMaterial strapMaterial;
    private String colorScheme;

    private BigDecimal listedPrice;//giá bán công khai

    private String imageUrl;
    private Integer lowStockThreshold;
    private Integer quantity;
    private Long version;
    private LocalDateTime deletedAt;

    public ProductVariant() {
    }

    public ProductVariant(String id, Product product, String sku, StrapMaterial strapMaterial,
                          String colorScheme, BigDecimal listedPrice, String imageUrl,
                           Integer lowStockThreshold, Integer quantity,
                          Long version, LocalDateTime deletedAt) {
        this.id = id;
        this.product = product;
        this.sku = sku;
        this.strapMaterial = strapMaterial;
        this.colorScheme = colorScheme;
        this.listedPrice = listedPrice;
        this.imageUrl = imageUrl;
        this.lowStockThreshold = lowStockThreshold;
        this.quantity = quantity;
        this.version = version;
        this.deletedAt = deletedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getProductId() { return product != null ? product.getId() : null; }
    public void setProductId(String productId) {
        if (productId == null) {
            this.product = null;
            return;
        }
        Product productReference = new Product();
        productReference.setId(productId);
        this.product = productReference;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public StrapMaterial getStrapMaterial() { return strapMaterial; }
    public void setStrapMaterial(StrapMaterial strapMaterial) { this.strapMaterial = strapMaterial; }

    public String getColorScheme() { return colorScheme; }
    public void setColorScheme(String colorScheme) { this.colorScheme = colorScheme; }

    public BigDecimal getListedPrice() { return listedPrice; }
    public void setListedPrice(BigDecimal listedPrice) { this.listedPrice = listedPrice; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }



    public Integer getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(Integer lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public void validate() {
        if (this.product == null || this.product.getId() == null || this.product.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "ID sản phẩm gốc không được trống");
        if (this.sku == null || this.sku.trim().isEmpty() || this.sku.length() > 50)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "SKU không hợp lệ");
        if (this.strapMaterial != null && (this.strapMaterial.getId() == null || this.strapMaterial.getId().trim().isEmpty()))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Chất liệu dây không được để trống");
        if (this.colorScheme == null || this.colorScheme.length() > 150)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Màu sắc không hợp lệ");
        if (this.listedPrice == null || this.listedPrice.compareTo(BigDecimal.ZERO) < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Giá bán không hợp lệ");

        if (this.quantity == null || this.quantity < 0) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số lượng không hợp lệ");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
