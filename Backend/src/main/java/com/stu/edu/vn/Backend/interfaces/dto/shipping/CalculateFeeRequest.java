package com.stu.edu.vn.Backend.interfaces.dto.shipping;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CalculateFeeRequest {
    private Double customerLat;
    private Double customerLng;
    
    @NotNull(message = "Service Type ID không được để trống")
    private Integer serviceTypeId;
    
    @NotNull(message = "Giá trị bảo hiểm không được để trống")
    @Min(value = 0, message = "Giá trị bảo hiểm phải lớn hơn hoặc bằng 0")
    private Long insuranceValue;
    
    //backend tự fill
    private Integer fromDistrictId;
    //backend tự fill
    private String fromWardCode;
    
    @NotNull(message = "Mã quận/huyện nhận không được để trống")
    private Integer toDistrictId;
    
    @NotNull(message = "Mã phường/xã nhận không được để trống")
    private String toWardCode;
    
    @NotNull(message = "Chiều cao không được để trống")
    @Min(value = 1, message = "Chiều cao phải lớn hơn 0")
    private Integer height;
    
    @NotNull(message = "Chiều dài không được để trống")
    @Min(value = 1, message = "Chiều dài phải lớn hơn 0")
    private Integer length;
    
    @NotNull(message = "Chiều rộng không được để trống")
    @Min(value = 1, message = "Chiều rộng phải lớn hơn 0")
    private Integer width;
    
    @NotNull(message = "Trọng lượng không được để trống")
    @Min(value = 1, message = "Trọng lượng phải lớn hơn 0")
    private Integer weight;
}
