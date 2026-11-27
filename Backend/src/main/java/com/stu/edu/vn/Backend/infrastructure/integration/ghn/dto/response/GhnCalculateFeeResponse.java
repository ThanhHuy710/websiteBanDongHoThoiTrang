package com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class GhnCalculateFeeResponse {
    
    private Integer code;
    private String message;
    @JsonProperty("code_message")
    private String codeMessage;
    private Data data;

    @lombok.Data
    public static class Data {
        @JsonProperty("total")
        private Long total;

        @JsonProperty("service_fee")
        private Long serviceFee;

        @JsonProperty("insurance_fee")
        private Long insuranceFee;

        @JsonProperty("pick_station_fee")
        private Long pickStationFee;

        @JsonProperty("coupon_value")
        private Long couponValue;

        @JsonProperty("r2s_fee")
        private Long r2sFee;

        @JsonProperty("return_again")
        private Long returnAgain;

        @JsonProperty("document_return")
        private Long documentReturn;

        @JsonProperty("double_check")
        private Long doubleCheck;

        @JsonProperty("cod_fee")
        private Long codFee;

        @JsonProperty("pick_remote_areas_fee")
        private Long pickRemoteAreasFee;

        @JsonProperty("deliver_remote_areas_fee")
        private Long deliverRemoteAreasFee;

        @JsonProperty("cod_failed_fee")
        private Long codFailedFee;
    }
}
