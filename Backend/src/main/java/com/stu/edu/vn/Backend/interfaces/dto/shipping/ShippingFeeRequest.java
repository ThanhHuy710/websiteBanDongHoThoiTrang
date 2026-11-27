package com.stu.edu.vn.Backend.interfaces.dto.shipping;

import lombok.Data;

@Data
public class ShippingFeeRequest {
    private Double lat;
    private Double lng;
    private Integer toDistrictId;
    private String toWardCode;
    private Integer insuranceValue;
}
