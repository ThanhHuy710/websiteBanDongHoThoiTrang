package com.stu.edu.vn.Backend.interfaces.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class UpdateProductVariantRequest {

    private String id;

    @NotBlank(message = "Mã SKU không được để trống.")
    @Size(max = 50, message = "Mã SKU không được vượt quá 50 ký tự.")
    private String sku;

    @Size(max = 36, message = "ID chất liệu dây đeo không được vượt quá 36 ký tự.")
    private String strapMaterialId;

    @NotBlank(message = "Mô tả phối màu không được để trống.")
    @Size(max = 150, message = "Mô tả phối màu không được vượt quá 150 ký tự.")
    private String colorScheme;

    @NotNull(message = "Giá niêm yết không được để trống.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá niêm yết phải lớn hơn 0.")
    private BigDecimal listedPrice;

    @Size(max = 255, message = "Đường dẫn ảnh không được vượt quá 255 ký tự.")
    private String imageUrl;


    @Min(value = 0, message = "Ngưỡng cảnh báo tồn kho không được âm.")
    private Integer lowStockThreshold;
}
