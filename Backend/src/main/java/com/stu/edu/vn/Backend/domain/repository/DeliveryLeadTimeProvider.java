package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.Branch;

import java.util.OptionalLong;

/**
 * Port cung cấp thời gian vận chuyển dự kiến mà không làm tầng application
 * phụ thuộc trực tiếp vào SDK/API của đơn vị vận chuyển.
 */
public interface DeliveryLeadTimeProvider {

    OptionalLong estimateLeadTime(Branch origin, Integer destinationDistrictId, String destinationWardCode);
}
