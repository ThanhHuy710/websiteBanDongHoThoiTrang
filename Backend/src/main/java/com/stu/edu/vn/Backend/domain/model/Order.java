package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//đơn hàng,đặt hàng
public class Order {

    private String id;
    private User user;
    private String userName;
    private BigDecimal totalAmount;
    private String status;
    private String shippingAddress;
    private LocalDateTime createdAt;
    private String cancelReason;
    private PaymentMethod paymentMethod;
    private Branch branch;
    private LocalDateTime deletedAt;
    private Long version;
    private List<OrderDetail> details = new ArrayList<>();

    public Order() {
    }

    public Order(String id, User user, String userName, BigDecimal totalAmount, String status, 
                 String shippingAddress, LocalDateTime createdAt, String cancelReason, 
                 PaymentMethod paymentMethod, Branch branch, LocalDateTime deletedAt, Long version, List<OrderDetail> details) {
        this.id = id;
        this.user = user;
        this.userName = userName;
        this.totalAmount = totalAmount;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.cancelReason = cancelReason;
        this.paymentMethod = paymentMethod;
        this.branch = branch;
        this.deletedAt = deletedAt;
        this.version = version;
        this.details = details != null ? details : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getUserId() {
        return user != null ? user.getId() : null;
    }

    public void setUserId(String userId) {
        if (userId == null) {
            this.user = null;
            return;
        }
        User userReference = new User();
        userReference.setId(userId);
        this.user = userReference;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentMethodId() {
        return paymentMethod != null ? paymentMethod.getId() : null;
    }

    public void setPaymentMethodId(String paymentMethodId) {
        if (paymentMethodId == null) {
            this.paymentMethod = null;
            return;
        }
        PaymentMethod paymentMethodReference = new PaymentMethod();
        paymentMethodReference.setId(paymentMethodId);
        this.paymentMethod = paymentMethodReference;
    }

    public Branch getBranch() {
        return branch;
    }

    public void setBranch(Branch branch) {
        this.branch = branch;
    }

    public String getBranchId() {
        return branch != null ? branch.getId() : null;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public List<OrderDetail> getDetails() {
        return details;
    }

    public void setDetails(List<OrderDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }


    public void validate() {
        if (this.user == null || this.user.getId() == null || this.user.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "User ID không được để trống");
        if (this.totalAmount == null || this.totalAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Tổng tiền không hợp lệ");
        if (this.status == null || this.status.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Trạng thái không được để trống");
        if (this.paymentMethod == null || this.paymentMethod.getId() == null || this.paymentMethod.getId().trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phương thức thanh toán không được để trống");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
