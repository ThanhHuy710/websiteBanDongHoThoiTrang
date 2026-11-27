package com.stu.edu.vn.Backend.infrastructure.integration.ghn;

import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.repository.ShippingFeeProvider;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.request.GhnCalculateFeeRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnCalculateFeeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.OptionalLong;

// Chuyển yêu cầu phí vận chuyển chuẩn sang API GHN.
@Slf4j
@Component
@RequiredArgsConstructor
public class GhnShippingFeeProvider implements ShippingFeeProvider {

    private static final int STANDARD_SERVICE_TYPE_ID = 2;
    private static final int STANDARD_HEIGHT_CM = 10;
    private static final int STANDARD_LENGTH_CM = 15;
    private static final int STANDARD_WIDTH_CM = 15;
    private static final int STANDARD_WEIGHT_GRAM = 500;

    private final GhnClient ghnClient;

    // Tính phí kiện tiêu chuẩn và trả rỗng nếu thông tin địa chỉ hoặc GHN không khả dụng.
    @Override
    public OptionalLong estimateShippingFee(
            Branch origin,
            Integer destinationDistrictId,
            String destinationWardCode) {
        if (origin == null
                || origin.getFromDistrictId() == null
                || origin.getFromWardCode() == null
                || destinationDistrictId == null
                || destinationWardCode == null
                || destinationWardCode.isBlank()) {
            return OptionalLong.empty();
        }

        try {
            GhnCalculateFeeRequest request = GhnCalculateFeeRequest.builder()
                    .serviceTypeId(STANDARD_SERVICE_TYPE_ID)
                    .insuranceValue(0L)
                    .fromDistrictId(origin.getFromDistrictId())
                    .fromWardCode(origin.getFromWardCode())
                    .toDistrictId(destinationDistrictId)
                    .toWardCode(destinationWardCode)
                    .height(STANDARD_HEIGHT_CM)
                    .length(STANDARD_LENGTH_CM)
                    .width(STANDARD_WIDTH_CM)
                    .weight(STANDARD_WEIGHT_GRAM)
                    .build();

            GhnCalculateFeeResponse response = ghnClient.calculateFee(request);
            if (response == null
                    || response.getCode() == null
                    || response.getCode() != 200
                    || response.getData() == null
                    || response.getData().getTotal() == null
                    || response.getData().getTotal() < 0) {
                return OptionalLong.empty();
            }
            return OptionalLong.of(response.getData().getTotal());
        } catch (Exception exception) {
            // Một lỗi GHN không được làm hỏng toàn bộ kết quả tra cứu kho nguồn.
            log.warn("Không thể tính phí GHN từ chi nhánh {}: {}",
                    origin.getId(), exception.getMessage());
            return OptionalLong.empty();
        }
    }
}
