package com.stu.edu.vn.Backend.interfaces.dto.warranty;

import com.stu.edu.vn.Backend.interfaces.dto.inventory.InventorySerialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ElectronicWarrantyResponse {
    private String id;
    private UserResponse buyerUser;
    private InventorySerialResponse serial;
    private LocalDate activationDate;
    private LocalDate expirationDate;
    private List<WarrantyClaimEligibilityResponse> claimEligibilities;
}
