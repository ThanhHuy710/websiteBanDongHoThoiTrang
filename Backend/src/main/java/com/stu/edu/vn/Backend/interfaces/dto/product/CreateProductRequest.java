package com.stu.edu.vn.Backend.interfaces.dto.product;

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
public class CreateProductRequest {

    @NotBlank(message = "Tên sản phẩm không được để trống.")
    @Size(max = 255, message = "Tên sản phẩm không được vượt quá 255 ký tự.")
    private String name;

    @Size(max = 36, message = "ID danh mục không được vượt quá 36 ký tự.")
    private String categoryId;

    @NotBlank(message = "ID thương hiệu không được để trống.")
    @Size(max = 36, message = "ID thương hiệu không được vượt quá 36 ký tự.")
    private String brandId;

    @Size(max = 36, message = "ID phân loại đồng hồ không được vượt quá 36 ký tự.")
    private String watchTypeId;

    @Size(max = 36, message = "ID loại bộ máy không được vượt quá 36 ký tự.")
    private String movementTypeId;

    @Size(max = 36, message = "ID kiểu dáng mặt không được vượt quá 36 ký tự.")
    private String dialShapeId;

    @Size(max = 36, message = "ID phong cách không được vượt quá 36 ký tự.")
    private String styleId;

    @Size(max = 36, message = "ID chất liệu mặt kính không được vượt quá 36 ký tự.")
    private String glassMaterialId;

    @Size(max = 50, message = "Thông số độ chống nước không được vượt quá 50 ký tự.")
    private String waterResistance;

    @Size(max = 30, message = "Kích thước mặt không được vượt quá 30 ký tự.")
    private String dialSize;

    private String detailedDescription;

    @NotNull(message = "Thời gian bảo hành không được để trống.")
    private Integer warrantyMonths = 12;

    @NotNull(message = "Danh sách biến thể không được null.")
    @NotEmpty(message = "Sản phẩm phải có ít nhất một biến thể.")
    @Valid
    private List<CreateProductVariantRequest> variants;
}
