package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WarrantyReceipt {

    private String id;
    private ElectronicWarranty warranty;
    private User receiverStaff;
    private WarrantyClaimType claimType;
    private String defectDescription;
    private String attachedImages;
    private String repairSolution;
    private WarrantyProcessingStatus processingStatus;
    private LocalDateTime receiptDate;
    private String repairLocation;
    private String shippingNote;
    private String outboundTrackingCode;
    private BigDecimal estimatedCost;
    private LocalDateTime deletedAt;

    public WarrantyReceipt() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ElectronicWarranty getWarranty() {
        return warranty;
    }

    public void setWarranty(ElectronicWarranty warranty) {
        this.warranty = warranty;
    }

    public String getWarrantyId() {
        return warranty != null ? warranty.getId() : null;
    }

    public void setWarrantyId(String warrantyId) {
        if (warrantyId == null) {
            warranty = null;
            return;
        }
        ElectronicWarranty warrantyReference = new ElectronicWarranty();
        warrantyReference.setId(warrantyId);
        warranty = warrantyReference;
    }

    public User getReceiverStaff() {
        return receiverStaff;
    }

    public WarrantyClaimType getClaimType() {
        return claimType;
    }

    public void setClaimType(WarrantyClaimType claimType) {
        this.claimType = claimType;
    }

    public void setReceiverStaff(User receiverStaff) {
        this.receiverStaff = receiverStaff;
    }

    public String getReceiverStaffId() {
        return receiverStaff != null ? receiverStaff.getId() : null;
    }

    public void setReceiverStaffId(String receiverStaffId) {
        if (receiverStaffId == null) {
            receiverStaff = null;
            return;
        }
        User staffReference = new User();
        staffReference.setId(receiverStaffId);
        receiverStaff = staffReference;
    }

    public String getDefectDescription() {
        return defectDescription;
    }

    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }

    public String getAttachedImages() {
        return attachedImages;
    }

    public void setAttachedImages(String attachedImages) {
        this.attachedImages = attachedImages;
    }

    public String getRepairSolution() {
        return repairSolution;
    }

    public void setRepairSolution(String repairSolution) {
        this.repairSolution = repairSolution;
    }

    public WarrantyProcessingStatus getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(WarrantyProcessingStatus processingStatus) {
        this.processingStatus = processingStatus;
    }

    public LocalDateTime getReceiptDate() {
        return receiptDate;
    }

    public void setReceiptDate(LocalDateTime receiptDate) {
        this.receiptDate = receiptDate;
    }

    public String getRepairLocation() {
        return repairLocation;
    }

    public void setRepairLocation(String repairLocation) {
        this.repairLocation = repairLocation;
    }

    public String getShippingNote() {
        return shippingNote;
    }

    public void setShippingNote(String shippingNote) {
        this.shippingNote = shippingNote;
    }

    public String getOutboundTrackingCode() {
        return outboundTrackingCode;
    }

    public void setOutboundTrackingCode(String outboundTrackingCode) {
        this.outboundTrackingCode = outboundTrackingCode;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public void validate() {
        if (warranty == null || warranty.getId() == null || warranty.getId().isBlank()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mã bảo hành điện tử không được để trống.");
        }
        if (defectDescription == null || defectDescription.isBlank()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mô tả lỗi không được để trống.");
        }
        if (processingStatus == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Trạng thái xử lý không được để trống.");
        }
        if (claimType == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Loại dịch vụ bảo hành không được để trống.");
        }
        if (repairLocation == null || repairLocation.isBlank()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Địa điểm tiếp nhận không được để trống.");
        }
        if (estimatedCost != null && estimatedCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Chi phí dự kiến không được âm.");
        }
    }
}
