package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

//Mã giảm giá
public class DiscountCode {
    private String id;
    private DiscountType type;
    private String code;
    private BigDecimal discountValue;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime deletedAt;
    private BigDecimal minOrderValue;
    private BigDecimal maxDiscountAmount;
    private String description;

    public DiscountCode() {
    }

    public DiscountCode(String id, DiscountType type, String code, BigDecimal discountValue, LocalDate startDate, LocalDate endDate, LocalDateTime deletedAt, BigDecimal minOrderValue, BigDecimal maxDiscountAmount, String description) {
        this.id = id;
        this.type = type;
        this.code = code;
        this.discountValue = discountValue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.deletedAt = deletedAt;
        this.minOrderValue = minOrderValue;
        this.maxDiscountAmount = maxDiscountAmount;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public DiscountType getType() {
        return type;
    }

    public void setType(DiscountType type) {
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public BigDecimal getMinOrderValue() {
        return minOrderValue;
    }

    public void setMinOrderValue(BigDecimal minOrderValue) {
        this.minOrderValue = minOrderValue;
    }

    public BigDecimal getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(BigDecimal maxDiscountAmount) {
        this.maxDiscountAmount = maxDiscountAmount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    public void validateForBasicUse(LocalDate currentDate) {
        if (deletedAt != null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã giảm giá đã bị xóa hoặc vô hiệu hóa");
        }
        if (startDate != null && currentDate.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã giảm giá chưa đến thời gian sử dụng");
        }
        if (endDate != null && currentDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã giảm giá đã quá hạn sử dụng");
        }
    }

    public void validateForApplication(BigDecimal totalItemPrice, LocalDate currentDate) {
        // Tái sử dụng logic kiểm tra cơ bản
        this.validateForBasicUse(currentDate);
        
        if (type == null || type.getCode() == null || type.getCode().isBlank()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Loại mã giảm giá không hợp lệ");
        }

        if (minOrderValue != null && totalItemPrice.compareTo(minOrderValue) < 0) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Giá trị đơn hàng chưa đạt mức tối thiểu để áp dụng mã này"
            );
        }
    }


    public void validate() {
        if (this.type == null || this.type.getId() == null || this.type.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Loại mã không được để trống");
        if (this.code == null || this.code.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã Code không được để trống");
        if (this.code.length() > 50)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã code không quá 50 kí tự");
        if (this.discountValue == null || this.discountValue.compareTo(java.math.BigDecimal.ZERO) < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Giá trị giảm không hợp lệ");
        if (this.startDate == null)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ngày bắt đầu không được để trống");
        if (this.endDate == null)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ngày kết thúc không được để trống");
        if (this.startDate.isAfter(this.endDate))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ngày bắt đầu phải trước ngày kết thúc");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
