package com.stu.edu.vn.Backend.interfaces.dto.product;

import com.stu.edu.vn.Backend.interfaces.dto.brand.BrandResponse;
import com.stu.edu.vn.Backend.interfaces.dto.category.CategoryResponse;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.DialShapeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.GlassMaterialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.MovementTypeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.style.StyleResponse;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.WatchTypeResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ProductResponse {
    private String id;
    private String name;
    private CategoryResponse category;
    private BrandResponse brand;
    private WatchTypeResponse watchType;
    private MovementTypeResponse movementType;
    private DialShapeResponse dialShape;
    private StyleResponse style;
    private GlassMaterialResponse glassMaterial;
    private String waterResistance;
    private String dialSize;
    private String detailedDescription;
    private Integer warrantyMonths;
    private LocalDateTime createdAt;
    private List<ProductVariantResponse> variants;
}
