package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//lịch sử thanh toán
public class PaymentHistory {
    private String id;
    private Order order;
    private PaymentMethod paymentMethod;
    private BigDecimal amount;
    private String transactionStatus;
    private LocalDateTime transactionDate;
    private LocalDateTime deletedAt;

    public PaymentHistory() {
    }

    public PaymentHistory(String id, Order order, PaymentMethod paymentMethod, BigDecimal amount, String transactionStatus, LocalDateTime transactionDate, LocalDateTime deletedAt) {
        this.id = id;
        this.order = order;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.transactionStatus = transactionStatus;
        this.transactionDate = transactionDate;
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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void validate() {
        if (this.order == null || this.order.getId() == null || this.order.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Order ID không được trống");
        if (this.paymentMethod == null || this.paymentMethod.getId() == null || this.paymentMethod.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phương thức thanh toán không được trống");
        if (this.amount == null || this.amount.compareTo(BigDecimal.ZERO) < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số tiền thanh toán không hợp lệ");
        if (this.transactionStatus == null || this.transactionStatus.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Trạng thái giao dịch không được trống");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}