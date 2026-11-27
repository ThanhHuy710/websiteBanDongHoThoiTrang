package com.stu.edu.vn.Backend.application.services.order;

import com.stu.edu.vn.Backend.application.services.inventory.BranchService;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.GhnClient;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.request.GhnCalculateFeeRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnCalculateFeeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.shipping.CalculateFeeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.shipping.CalculateFeeResponse;
import com.stu.edu.vn.Backend.domain.model.Branch;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// Chọn chi nhánh giao hàng và tính phí vận chuyển qua GHN.
@Service
@RequiredArgsConstructor
public class ShippingService {

    private static final Logger logger = LoggerFactory.getLogger(ShippingService.class);
    private final GhnClient ghnClient;
    private final BranchService branchService;

    // Tính phí giao hàng từ chi nhánh phù hợp đến địa chỉ khách hàng.
    public CalculateFeeResponse calculateFee(CalculateFeeRequest request) {
        logger.info("Bắt đầu tính phí vận chuyển qua GHN (hàng nhẹ) đến Quận {}", 
                request.getToDistrictId());

        try {
            if (request.getCustomerLat() == null || request.getCustomerLng() == null) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST); // Cần có tọa độ
            }

            // Chọn trong Top 3 Haversine theo thời gian giao dự kiến nhanh nhất của GHN.
            Branch nearestBranch = branchService.findNearestBranch(
                    request.getCustomerLat(),
                    request.getCustomerLng(),
                    request.getToDistrictId(),
                    request.getToWardCode()
            );

            if (nearestBranch.getFromDistrictId() == null || nearestBranch.getFromWardCode() == null) {
                logger.error("Chi nhánh {} chưa cấu hình mã Tỉnh/Huyện GHN", nearestBranch.getId());
                throw new BusinessException(ErrorCode.BRANCH_NOT_FOUND);
            }
            //gọi để lấy phí ghn
            GhnCalculateFeeRequest.GhnCalculateFeeRequestBuilder builder = GhnCalculateFeeRequest.builder()
                    .serviceTypeId(request.getServiceTypeId())
                    .insuranceValue(request.getInsuranceValue())
                    .fromDistrictId(nearestBranch.getFromDistrictId())
                    .fromWardCode(nearestBranch.getFromWardCode())
                    .toDistrictId(request.getToDistrictId())
                    .toWardCode(request.getToWardCode())
                    .height(request.getHeight())
                    .length(request.getLength())
                    .width(request.getWidth())
                    .weight(request.getWeight());

            GhnCalculateFeeRequest ghnRequest = builder.build();

            GhnCalculateFeeResponse ghnResponse = ghnClient.calculateFee(ghnRequest);

            if (ghnResponse == null || ghnResponse.getCode() != 200 || ghnResponse.getData() == null) {
                logger.error("GHN trả về lỗi hoặc không có dữ liệu: {}", ghnResponse != null ? ghnResponse.getMessage() : "null");
                throw new BusinessException(ErrorCode.GHN_INTEGRATION_ERROR);
            }

            logger.info("Tính phí vận chuyển thành công. Phí GHN: {}", ghnResponse.getData().getTotal());

            return CalculateFeeResponse.builder()
                    .branchId(nearestBranch.getId())
                    .totalFee(ghnResponse.getData().getTotal())
                    .serviceFee(ghnResponse.getData().getServiceFee())
                    .insuranceFee(ghnResponse.getData().getInsuranceFee())
                    .build();
                    
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Lỗi bất ngờ khi gọi GHN API: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.GHN_INTEGRATION_ERROR);
        }
    }
}
