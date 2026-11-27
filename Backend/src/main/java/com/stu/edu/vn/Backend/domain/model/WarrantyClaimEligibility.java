package com.stu.edu.vn.Backend.domain.model;

public record WarrantyClaimEligibility(
        WarrantyClaimType claimType,
        boolean available,
        boolean complimentary,
        String message
) {
}
