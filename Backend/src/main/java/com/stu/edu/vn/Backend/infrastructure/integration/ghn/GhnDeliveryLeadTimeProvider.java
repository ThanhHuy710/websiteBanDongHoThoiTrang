package com.stu.edu.vn.Backend.infrastructure.integration.ghn;

import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.repository.DeliveryLeadTimeProvider;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.request.GhnLeadTimeRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnLeadTimeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.OptionalLong;

@Slf4j
@Component
@RequiredArgsConstructor
public class GhnDeliveryLeadTimeProvider implements DeliveryLeadTimeProvider {

    private static final int STANDARD_SERVICE_ID = 53320;

    private final GhnClient ghnClient;

    @Override
    public OptionalLong estimateLeadTime(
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
            GhnLeadTimeRequest request = GhnLeadTimeRequest.builder()
                    .fromDistrictId(origin.getFromDistrictId())
                    .fromWardCode(origin.getFromWardCode())
                    .toDistrictId(destinationDistrictId)
                    .toWardCode(destinationWardCode)
                    .serviceId(STANDARD_SERVICE_ID)
                    .build();

            GhnLeadTimeResponse response = ghnClient.calculateLeadTime(request);
            if (response == null || response.getCode() == null || response.getCode() != 200
                    || response.getData() == null || response.getData().getLeadtime() == null) {
                return OptionalLong.empty();
            }

            long leadTime = response.getData().getLeadtime();
            return leadTime >= 0 ? OptionalLong.of(leadTime) : OptionalLong.empty();
        } catch (Exception exception) {
            log.warn("Không thể lấy thời gian GHN cho chi nhánh {}: {}",
                    origin.getId(), exception.getMessage());
            return OptionalLong.empty();
        }
    }
}
