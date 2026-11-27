package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.WarrantyClaimEligibility;
import com.stu.edu.vn.Backend.domain.model.WarrantyClaimType;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class WarrantyClaimPolicy {

    public static final String WATCH_CATEGORY_ID = "d9be03a6-d260-4a0e-a911-3fb4c451debf";
    public static final String ACCESSORY_CATEGORY_ID = "86ba938a-9b26-4c4f-99ef-ee44e24f7ad0";
    private static final int COMPLIMENTARY_SERVICE_MONTHS = 12;
    private static final BigDecimal OILING_FEE = new BigDecimal("400000");
    private static final BigDecimal GLASS_POLISHING_FEE = new BigDecimal("150000");

    public List<WarrantyClaimEligibility> getEligibilities(
            ElectronicWarranty warranty,
            LocalDate requestedDate) {
        return Arrays.stream(WarrantyClaimType.values())
                .map(type -> evaluate(warranty, type, requestedDate))
                .toList();
    }

    public WarrantyClaimEligibility evaluate(
            ElectronicWarranty warranty,
            WarrantyClaimType claimType,
            LocalDate requestedDate) {
        if (!isWatch(warranty)) {
            return new WarrantyClaimEligibility(
                    claimType,
                    false,
                    false,
                    "Các chính sách bảo hành này chỉ áp dụng cho sản phẩm đồng hồ."
            );
        }

        return switch (claimType) {
            case BATTERY_REPLACEMENT -> new WarrantyClaimEligibility(
                    claimType,
                    true,
                    true,
                    "Miễn phí thay pin trọn đời."
            );
            case OILING, GLASS_POLISHING -> evaluateTwelveMonthService(
                    warranty,
                    claimType,
                    requestedDate
            );
            case NORMAL_REPAIR -> evaluateManufacturerWarranty(warranty, requestedDate);
        };
    }

    public void validateAvailable(
            ElectronicWarranty warranty,
            WarrantyClaimType claimType,
            LocalDate requestedDate) {
        WarrantyClaimEligibility eligibility = evaluate(warranty, claimType, requestedDate);
        if (!eligibility.available()) {
            ErrorCode errorCode = claimType == WarrantyClaimType.NORMAL_REPAIR
                    ? ErrorCode.WARRANTY_EXPIRED
                    : ErrorCode.VALIDATION_ERROR;
            throw new BusinessException(errorCode, eligibility.message());
        }
    }

    public boolean isComplimentary(
            ElectronicWarranty warranty,
            WarrantyClaimType claimType,
            LocalDate requestedDate) {
        return evaluate(warranty, claimType, requestedDate).complimentary();
    }

    public BigDecimal getFixedServiceCost(
            ElectronicWarranty warranty,
            WarrantyClaimType claimType,
            LocalDate requestedDate) {
        return switch (claimType) {
            case BATTERY_REPLACEMENT -> BigDecimal.ZERO;
            case OILING -> isComplimentary(warranty, claimType, requestedDate)
                    ? BigDecimal.ZERO
                    : OILING_FEE;
            case GLASS_POLISHING -> isComplimentary(warranty, claimType, requestedDate)
                    ? BigDecimal.ZERO
                    : GLASS_POLISHING_FEE;
            case NORMAL_REPAIR -> null;
        };
    }

    private WarrantyClaimEligibility evaluateTwelveMonthService(
            ElectronicWarranty warranty,
            WarrantyClaimType claimType,
            LocalDate requestedDate) {
        LocalDate freeUntil = warranty.getActivationDate().plusMonths(COMPLIMENTARY_SERVICE_MONTHS);
        boolean complimentary = !requestedDate.isAfter(freeUntil);
        String serviceName = claimType == WarrantyClaimType.OILING ? "lau dầu" : "đánh bóng";
        String fee = claimType == WarrantyClaimType.OILING ? "400.000 ₫" : "150.000 ₫";
        String message = complimentary
                ? "Miễn phí " + serviceName + " trong 12 tháng đầu."
                : "Đã hết 12 tháng miễn phí; phí " + serviceName + " cố định là " + fee + ".";
        return new WarrantyClaimEligibility(claimType, true, complimentary, message);
    }

    private WarrantyClaimEligibility evaluateManufacturerWarranty(
            ElectronicWarranty warranty,
            LocalDate requestedDate) {
        boolean available = warranty.getExpirationDate() != null
                && !requestedDate.isAfter(warranty.getExpirationDate());
        return new WarrantyClaimEligibility(
                WarrantyClaimType.NORMAL_REPAIR,
                available,
                available,
                available
                        ? "Sản phẩm còn thời hạn bảo hành chính hãng."
                        : "Sản phẩm đã hết thời hạn bảo hành chính hãng."
        );
    }

    private boolean isWatch(ElectronicWarranty warranty) {
        Product product = warranty != null
                && warranty.getSerial() != null
                && warranty.getSerial().getVariant() != null
                ? warranty.getSerial().getVariant().getProduct()
                : null;
        return product != null
                && product.getCategory() != null
                && WATCH_CATEGORY_ID.equals(product.getCategory().getId());
    }
}
