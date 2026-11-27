package com.stu.edu.vn.Backend.interfaces.dto.importticket;

import jakarta.validation.Valid;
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
public class ImportTicketCreateRequest {

    @NotBlank(message = "Mã nhà cung cấp không được để trống")
    @Size(max = 36, message = "Mã nhà cung cấp phải đúng định dạng UUID 36 ký tự")
    private String supplierId;

    @NotBlank(message = "Mã kho nhận không được để trống")
    @Size(max = 36, message = "Mã kho nhận phải đúng định dạng UUID 36 ký tự")
    private String receivingWarehouseId;

    @NotBlank(message = "Mã admin lập phiếu không được để trống")
    @Size(max = 36, message = "Mã admin lập phiếu phải đúng định dạng UUID 36 ký tự")
    private String adminId;

    private String note;

    @NotEmpty(message = "Chi tiết phiếu nhập không được rỗng")
    @NotNull(message = "Chi tiết phiếu nhập không được để trống")
    @Valid
    private List<ImportDetailRequest> details;
}
