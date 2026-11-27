package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.interfaces.dto.product.CreateProductRequest;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductResponse;
import com.stu.edu.vn.Backend.interfaces.dto.product.UpdateProductRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;


@Mapper(
        componentModel = "spring",
        uses = {
                BrandMapper.class,
                CategoryMapper.class,
                WatchTypeMapper.class,
                MovementTypeMapper.class,
                DialShapeMapper.class,
                StyleMapper.class,
                GlassMaterialMapper.class,
                ProductVariantMapper.class
        }
)
public interface ProductMapper {

    @org.mapstruct.Mapping(source = "categoryId", target = "category.id")
    @org.mapstruct.Mapping(source = "brandId", target = "brand.id")
    @org.mapstruct.Mapping(source = "watchTypeId", target = "watchType.id")
    @org.mapstruct.Mapping(source = "movementTypeId", target = "movementType.id")
    @org.mapstruct.Mapping(source = "dialShapeId", target = "dialShape.id")
    @org.mapstruct.Mapping(source = "styleId", target = "style.id")
    @org.mapstruct.Mapping(source = "glassMaterialId", target = "glassMaterial.id")
    Product requestToDomain(CreateProductRequest request);

    ProductResponse domainToResponse(Product domain);

    @org.mapstruct.Mapping(source = "categoryId", target = "category.id")
    @org.mapstruct.Mapping(source = "brandId", target = "brand.id")
    @org.mapstruct.Mapping(source = "watchTypeId", target = "watchType.id")
    @org.mapstruct.Mapping(source = "movementTypeId", target = "movementType.id")
    @org.mapstruct.Mapping(source = "dialShapeId", target = "dialShape.id")
    @org.mapstruct.Mapping(source = "styleId", target = "style.id")
    @org.mapstruct.Mapping(source = "glassMaterialId", target = "glassMaterial.id")
    @org.mapstruct.Mapping(target = "variants", ignore = true)
    void updateDomainFromRequest(UpdateProductRequest request, @MappingTarget Product target);

    PageResult<ProductResponse> listDomainToResponse(PageResult<Product> page);
}
