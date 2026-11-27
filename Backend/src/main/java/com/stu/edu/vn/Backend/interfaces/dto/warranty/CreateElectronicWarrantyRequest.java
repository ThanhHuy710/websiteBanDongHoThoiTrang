package com.stu.edu.vn.Backend.interfaces.dto.warranty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateElectronicWarrantyRequest {
    
    @NotBlank(message = "Mã khách hàng không được để trống")
    private String buyerUserId;

    @NotBlank(message = "Mã Serial sản phẩm không được để trống")
    private String serialId;

    @NotNull(message = "Ngày kích hoạt không được để trống")
    private LocalDate activationDate;

    @NotNull(message = "Ngày hết hạn không được để trống")
    private LocalDate expirationDate;
}
