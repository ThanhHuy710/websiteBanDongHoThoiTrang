package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CustomerRank {

    private String id;
    private String name;
    private BigDecimal minSpend;
    private BigDecimal discountPercent;
    private Boolean isFreeShipping;
    private LocalDateTime deletedAt;

    public CustomerRank() {
    }

    public CustomerRank(
            String id,
            String name,
            BigDecimal minSpend,
            BigDecimal discountPercent,
            Boolean isFreeShipping,
            LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.minSpend = minSpend;
        this.discountPercent = discountPercent;
        this.isFreeShipping = isFreeShipping;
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

    public BigDecimal getMinSpend() {
        return minSpend;
    }

    public void setMinSpend(BigDecimal minSpend) {
        this.minSpend = minSpend;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public Boolean getIsFreeShipping() {
        return isFreeShipping;
    }

    public void setIsFreeShipping(Boolean freeShipping) {
        isFreeShipping = freeShipping;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void validate() {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên hạng khách hàng không được để trống.");
        }
        if (name.length() > 50) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tên hạng khách hàng không vượt quá 50 ký tự.");
        }
        if (minSpend == null || minSpend.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mức chi tiêu tối thiểu phải lớn hơn hoặc bằng 0.");
        }
        if (discountPercent == null
                || discountPercent.compareTo(BigDecimal.ZERO) < 0
                || discountPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phần trăm giảm giá phải nằm trong khoảng từ 0 đến 100.");
        }
        if (isFreeShipping == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Trạng thái miễn phí vận chuyển không được để trống.");
        }
    }
}
