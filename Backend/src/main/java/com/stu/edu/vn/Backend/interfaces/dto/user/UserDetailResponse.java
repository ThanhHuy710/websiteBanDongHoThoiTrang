package com.stu.edu.vn.Backend.interfaces.dto.user;

import com.stu.edu.vn.Backend.interfaces.dto.branch.BranchResponse;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.CustomerRankResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class UserDetailResponse {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String avatarUrl;
    private String gender;
    private LocalDate dateOfBirth;
    private BranchResponse branch;
    private String role;
    private BigDecimal totalSpent;
    private CustomerRankResponse rank;
    private Integer toProvinceId;
    private Integer toDistrictId;
    private String toWardCode;
    private String detailedAddress;
    private Boolean isActive;
}
