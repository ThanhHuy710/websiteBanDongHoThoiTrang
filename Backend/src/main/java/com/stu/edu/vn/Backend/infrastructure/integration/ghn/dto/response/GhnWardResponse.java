package com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class GhnWardResponse {
    private Integer code;
    private String message;
    private List<WardData> data;

    @Data
    public static class WardData {
        @JsonProperty("WardCode")
        private String wardCode;

        @JsonProperty("DistrictID")
        private Integer districtID;

        @JsonProperty("WardName")
        private String wardName;
    }
}
