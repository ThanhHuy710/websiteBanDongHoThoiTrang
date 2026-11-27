package com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class GhnDistrictResponse {
    private Integer code;
    private String message;
    private List<DistrictData> data;

    @Data
    public static class DistrictData {
        @JsonProperty("DistrictID")
        private Integer districtID;

        @JsonProperty("ProvinceID")
        private Integer provinceID;

        @JsonProperty("DistrictName")
        private String districtName;
    }
}
