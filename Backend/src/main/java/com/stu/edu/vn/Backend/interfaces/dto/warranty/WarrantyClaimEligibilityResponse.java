package com.stu.edu.vn.Backend.interfaces.dto.warranty;

import com.stu.edu.vn.Backend.domain.model.WarrantyClaimType;

public record WarrantyClaimEligibilityResponse(
        WarrantyClaimType claimType,
        boolean available,
        boolean complimentary,
        String message
) {
}
