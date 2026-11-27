package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.time.LocalDateTime;

//chi tiết giỏ hàng
public class CartDetail {

    private String id;
    private String cartId;
    private ProductVariant variant;
    private Integer quantity;
    private LocalDateTime deletedAt;

    public CartDetail() {
    }

    public CartDetail(String id, String cartId, ProductVariant variant, Integer quantity) {
        this.id = id;
        this.cartId = cartId;
        this.variant = variant;
        this.quantity = quantity;
    }

    public CartDetail(String id, String cartId, ProductVariant variant, Integer quantity, LocalDateTime deletedAt) {
        this.id = id;
        this.cartId = cartId;
        this.variant = variant;
        this.quantity = quantity;
        this.deletedAt = deletedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCartId() {
        return cartId;
    }

    public void setCartId(String cartId) {
        this.cartId = cartId;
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

    public void setVariantId(String variantId) {
        if (variantId == null) {
            this.variant = null;
            return;
        }
        ProductVariant variantReference = new ProductVariant();
        variantReference.setId(variantId);
        this.variant = variantReference;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }


    public void validate() {
        if (this.cartId == null || this.cartId.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Cart ID không được để trống");
        if (this.variant == null || this.variant.getId() == null || this.variant.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Variant ID không được để trống");
        if (this.quantity == null || this.quantity <= 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số lượng phải > 0");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
