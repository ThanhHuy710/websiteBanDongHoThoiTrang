package com.stu.edu.vn.Backend.interfaces.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class OrderFulfillRequest {

    @NotBlank(message = "Mã đơn hàng không được để trống")
    @Size(max = 36, message = "Mã đơn hàng phải đúng định dạng UUID 36 ký tự")
    private String orderId;

    @NotBlank(message = "Mã admin duyệt đơn không được để trống")
    @Size(max = 36, message = "Mã admin duyệt đơn phải đúng định dạng UUID 36 ký tự")
    private String adminId;

    @NotBlank(message = "Mã chi nhánh thực hiện xuất không được để trống")
    @Size(max = 36, message = "Mã chi nhánh thực hiện xuất phải đúng định dạng UUID 36 ký tự")
    private String branchId;

    @NotEmpty(message = "Danh sách mã Serial xuất kho không được rỗng")
    @NotNull(message = "Danh sách mã Serial xuất kho không được để trống")
    private List<String> serialCodes;
}
