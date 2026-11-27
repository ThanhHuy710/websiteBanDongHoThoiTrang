package com.stu.edu.vn.Backend.interfaces.dto.warranty;

import com.stu.edu.vn.Backend.domain.model.WarrantyClaimType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateWarrantyClaimRequest {

    @NotBlank(message = "Mã bảo hành điện tử không được để trống")
    @Size(max = 36, message = "Mã bảo hành điện tử không vượt quá 36 ký tự")
    private String warrantyId;

    @NotNull(message = "Loại dịch vụ bảo hành không được để trống")
    private WarrantyClaimType claimType;

    @NotBlank(message = "Mô tả lỗi không được để trống")
    @Size(max = 5000, message = "Mô tả lỗi không vượt quá 5000 ký tự")
    private String defectDescription;

    @Size(max = 10000, message = "Danh sách hình ảnh đính kèm quá dài")
    private String attachedImages;
}
