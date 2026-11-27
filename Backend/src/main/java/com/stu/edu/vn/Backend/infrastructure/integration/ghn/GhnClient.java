package com.stu.edu.vn.Backend.infrastructure.integration.ghn;

import com.stu.edu.vn.Backend.infrastructure.integration.ghn.config.GhnFeignConfig;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.request.GhnCalculateFeeRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnCalculateFeeResponse;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.request.GhnLeadTimeRequest;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnLeadTimeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnProvinceResponse;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnDistrictResponse;
import com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response.GhnWardResponse;

@FeignClient(
        name = "ghn-client",
        configuration = GhnFeignConfig.class
)
public interface GhnClient {

    @PostMapping("/shiip/public-api/v2/shipping-order/fee")
    GhnCalculateFeeResponse calculateFee(@RequestBody GhnCalculateFeeRequest request);

    @PostMapping("/shiip/public-api/v2/shipping-order/leadtime")
    GhnLeadTimeResponse calculateLeadTime(@RequestBody GhnLeadTimeRequest request);

    @GetMapping("/shiip/public-api/master-data/province")
    GhnProvinceResponse getProvinces();

    @GetMapping("/shiip/public-api/master-data/district")
    GhnDistrictResponse getDistricts(@RequestParam("province_id") Integer provinceId);

    @GetMapping("/shiip/public-api/master-data/ward")
    GhnWardResponse getWards(@RequestParam("district_id") Integer districtId);
}
