package com.stu.edu.vn.Backend.domain.model;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//khách hàng,admin,nhân viên
public class User {

    private String id;
    private String keycloakUuid;
    private String username;
    private String fullName;
    private String email;
    private String avatarUrl;
    private String phoneNumber;
    private String gender;
    private java.time.LocalDate dateOfBirth;
    private Branch branch;
    private String role;
    private BigDecimal totalSpent = BigDecimal.ZERO;
    private CustomerRank rank;
    private Integer toProvinceId;
    private Integer toDistrictId;
    private String toWardCode;
    private String detailedAddress;
    private LocalDateTime deletedAt;
    private Boolean isActive = true;

    public User() {
    }

    public User(String id, String keycloakUuid, String username, String fullName, String email, 
                String avatarUrl, String phoneNumber, String gender, java.time.LocalDate dateOfBirth, 
                Branch branch, String role, Integer toProvinceId, Integer toDistrictId, String toWardCode, String detailedAddress, LocalDateTime deletedAt, Boolean isActive) {
        this.id = id;
        this.keycloakUuid = keycloakUuid;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.branch = branch;
        this.role = role;
        this.totalSpent = BigDecimal.ZERO;
        this.toProvinceId = toProvinceId;
        this.toDistrictId = toDistrictId;
        this.toWardCode = toWardCode;
        this.detailedAddress = detailedAddress;
        this.deletedAt = deletedAt;
        this.isActive = isActive;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getKeycloakUuid() {
        return keycloakUuid;
    }

    public void setKeycloakUuid(String keycloakUuid) {
        this.keycloakUuid = keycloakUuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public java.time.LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(java.time.LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    public void setBranchId(String branchId) {
        if (branchId == null) {
            this.branch = null;
            return;
        }
        Branch branchReference = new Branch();
        branchReference.setId(branchId);
        this.branch = branchReference;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        this.totalSpent = totalSpent != null ? totalSpent : BigDecimal.ZERO;
    }

    public CustomerRank getRank() {
        return rank;
    }

    public void setRank(CustomerRank rank) {
        this.rank = rank;
    }

    public String getRankId() {
        return rank != null ? rank.getId() : null;
    }

    public void setRankId(String rankId) {
        if (rankId == null) {
            this.rank = null;
            return;
        }
        CustomerRank rankReference = new CustomerRank();
        rankReference.setId(rankId);
        this.rank = rankReference;
    }

    public Integer getToProvinceId() {
        return toProvinceId;
    }

    public void setToProvinceId(Integer toProvinceId) {
        this.toProvinceId = toProvinceId;
    }

    public Integer getToDistrictId() {
        return toDistrictId;
    }

    public void setToDistrictId(Integer toDistrictId) {
        this.toDistrictId = toDistrictId;
    }

    public String getToWardCode() {
        return toWardCode;
    }

    public void setToWardCode(String toWardCode) {
        this.toWardCode = toWardCode;
    }

    public String getDetailedAddress() {
        return detailedAddress;
    }

    public void setDetailedAddress(String detailedAddress) {
        this.detailedAddress = detailedAddress;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }


    public void validate() {
        if ("ADMIN".equals(this.role) || "STAFF".equals(this.role)) {
            if (this.branch == null) {
                throw new IllegalArgumentException("Nhân viên (STAFF) hoặc quản trị viên (ADMIN) phải có mã chi nhánh.");
            }
        }
        if (this.username == null || this.username.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Username không được để trống");
        if (this.username.length() > 50) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Username không vượt quá 50 ký tự");
        if (this.fullName == null || this.fullName.trim().isEmpty())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Họ tên không được để trống");
        if (this.fullName.length() > 150) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Họ tên không vượt quá 150 ký tự");
        if (this.email == null || !this.email.contains("@"))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Email không hợp lệ");
        if (this.email.length() > 100) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Email không vượt quá 100 ký tự");
    }

    public void validateForCreate() {
        validate();
    }

    public void validateForUpdate() {
        validate();
    }
}
