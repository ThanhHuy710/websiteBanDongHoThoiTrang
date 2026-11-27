package com.stu.edu.vn.Backend.interfaces.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OrderCreateRequest {

    @NotBlank(message = "Mã người dùng không được để trống")
    @Size(max = 36, message = "Mã người dùng phải đúng định dạng UUID 36 ký tự")
    private String userId;

    @NotBlank(message = "Mã phương thức thanh toán không được để trống")
    @Size(max = 36, message = "Mã phương thức thanh toán phải đúng định dạng UUID 36 ký tự")
    private String paymentMethodId;

    @NotBlank(message = "Địa chỉ nhận hàng không được để trống")
    @Size(max = 255, message = "Địa chỉ nhận hàng không vượt quá 255 ký tự")
    private String shippingAddress;

    private String provinceCode;
    private String districtCode;
    private String wardCode;

    @NotBlank(message = "Mã chi nhánh xử lý không được để trống")
    @Size(max = 36, message = "Mã chi nhánh phải đúng định dạng UUID 36 ký tự")
    private String branchId;

    @NotNull(message = "Phí vận chuyển không được để trống")
    @PositiveOrZero(message = "Phí vận chuyển không được âm")
    private Long shippingFee;

    @NotNull(message = "Vĩ độ (latitude) không được để trống")
    private Double latitude;

    @NotNull(message = "Kinh độ (longitude) không được để trống")
    private Double longitude;

    @NotEmpty(message = "Chi tiết đơn hàng không được rỗng")
    @NotNull(message = "Chi tiết đơn hàng không được để trống")
    @Valid
    private List<OrderDetailCreateRequest> details;

    @Size(max = 50, message = "Mã giảm giá không được vượt quá 50 ký tự")
    private String discountCode;
}
