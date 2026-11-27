package com.stu.edu.vn.Backend.interfaces.dto.transferticket;

public class BranchStockDTO {
    private String branchId;
    private String branchName;
    private long stockQuantity;
    private Double distance;
    private Long leadTime;
    private Long shippingFee;

    public BranchStockDTO() {}

    public BranchStockDTO(String branchId, String branchName, long stockQuantity) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.stockQuantity = stockQuantity;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public long getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(long stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Long getLeadTime() {
        return leadTime;
    }

    public void setLeadTime(Long leadTime) {
        this.leadTime = leadTime;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Long getShippingFee() {
        return shippingFee;
    }

    public void setShippingFee(Long shippingFee) {
        this.shippingFee = shippingFee;
    }
}
