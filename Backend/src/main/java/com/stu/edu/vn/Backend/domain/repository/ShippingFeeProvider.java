package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.Branch;

import java.util.OptionalLong;

// Cung cấp phí vận chuyển dự kiến mà không làm application phụ thuộc trực tiếp vào GHN.
public interface ShippingFeeProvider {

    // Ước tính phí gửi một kiện tiêu chuẩn từ chi nhánh nguồn đến điểm nhận.
    OptionalLong estimateShippingFee(
            Branch origin,
            Integer destinationDistrictId,
            String destinationWardCode);
}
