package com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GhnCalculateFeeRequest {

    @JsonProperty("service_type_id")
    private Integer serviceTypeId;

    @JsonProperty("insurance_value")
    private Long insuranceValue;

    @JsonProperty("from_district_id")
    private Integer fromDistrictId;

    @JsonProperty("from_ward_code")
    private String fromWardCode;

    @JsonProperty("coupon")
    private String coupon;

    @JsonProperty("to_district_id")
    private Integer toDistrictId;

    @JsonProperty("to_ward_code")
    private String toWardCode;

    @JsonProperty("height")
    private Integer height;

    @JsonProperty("length")
    private Integer length;

    @JsonProperty("weight")
    private Integer weight;

    @JsonProperty("width")
    private Integer width;
}
