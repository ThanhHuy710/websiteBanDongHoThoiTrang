package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
//chi tiết đơn hàng,đặt hàng
public class OrderDetail {

    private String id;
    private Order order;
    private ProductVariant variant;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
    private InventorySerial physicalSerial;
    private LocalDateTime deletedAt;

    public OrderDetail() {
    }

    public OrderDetail(String id, Order order, ProductVariant variant, Integer quantity, 
                       BigDecimal priceAtPurchase, InventorySerial physicalSerial, LocalDateTime deletedAt) {
        this.id = id;
        this.order = order;
        this.variant = variant;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
        this.physicalSerial = physicalSerial;
        this.deletedAt = deletedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public String getOrderId() {
        return order != null ? order.getId() : null;
    }

    public void setOrderId(String orderId) {
        if (orderId == null) {
            this.order = null;
            return;
        }
        Order orderReference = new Order();
        orderReference.setId(orderId);
        this.order = orderReference;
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

    public BigDecimal getPriceAtPurchase() {
        return priceAtPurchase;
    }

    public void setPriceAtPurchase(BigDecimal priceAtPurchase) {
        this.priceAtPurchase = priceAtPurchase;
    }

    public InventorySerial getPhysicalSerial() {
        return physicalSerial;
    }

    public void setPhysicalSerial(InventorySerial physicalSerial) {
        this.physicalSerial = physicalSerial;
    }

    public String getPhysicalSerialId() {
        return physicalSerial != null ? physicalSerial.getId() : null;
    }

    public void setPhysicalSerialId(String physicalSerialId) {
        if (physicalSerialId == null) {
            this.physicalSerial = null;
            return;
        }
        InventorySerial serialReference = new InventorySerial();
        serialReference.setId(physicalSerialId);
        this.physicalSerial = serialReference;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }


    public void validate() {
        if (this.order == null || this.order.getId() == null || this.order.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Order ID không được để trống");
        if (this.variant == null || this.variant.getId() == null || this.variant.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Variant ID không được để trống");
        if (this.quantity == null || this.quantity <= 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số lượng phải > 0");
        if (this.priceAtPurchase == null || this.priceAtPurchase.compareTo(BigDecimal.ZERO) < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Giá mua không hợp lệ");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
