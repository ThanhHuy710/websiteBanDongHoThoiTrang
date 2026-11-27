package com.stu.edu.vn.Backend.infrastructure.integration.ghn.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class GhnProvinceResponse {
    private Integer code;
    private String message;
    private List<ProvinceData> data;

    @Data
    public static class ProvinceData {
        @JsonProperty("ProvinceID")
        private Integer provinceID;

        @JsonProperty("ProvinceName")
        private String provinceName;
    }
}
