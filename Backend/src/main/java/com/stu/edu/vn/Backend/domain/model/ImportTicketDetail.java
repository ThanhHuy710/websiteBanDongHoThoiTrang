package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//Chi tiết phiếu nhập
public class ImportTicketDetail {

    private String id;
    private ImportTicket ticket;
    private ProductVariant variant;
    private Integer quantity;
    private BigDecimal unitPrice;
    private LocalDateTime deletedAt;

    public ImportTicketDetail() {
    }

    public ImportTicketDetail(String id, ImportTicket ticket, ProductVariant variant, Integer quantity,
                              BigDecimal unitPrice, LocalDateTime deletedAt) {
        this.id = id;
        this.ticket = ticket;
        this.variant = variant;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.deletedAt = deletedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ImportTicket getTicket() {
        return ticket;
    }

    public void setTicket(ImportTicket ticket) {
        this.ticket = ticket;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }


    public void validate() {
        if (this.ticket == null || this.ticket.getId() == null || this.ticket.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ticket ID không được để trống");
        if (this.variant == null || this.variant.getId() == null || this.variant.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Variant ID không được để trống");
        if (this.quantity == null || this.quantity <= 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số lượng phải > 0");
        if (this.unitPrice == null || this.unitPrice.compareTo(BigDecimal.ZERO) < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Đơn giá không hợp lệ");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
