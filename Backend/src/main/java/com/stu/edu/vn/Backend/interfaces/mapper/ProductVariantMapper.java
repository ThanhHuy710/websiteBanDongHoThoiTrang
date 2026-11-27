package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.interfaces.dto.product.CreateProductVariantRequest;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductVariantResponse;
import com.stu.edu.vn.Backend.interfaces.dto.product.UpdateProductVariantRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(
        componentModel = "spring",
        uses = {ProductSummaryMapper.class, StrapMaterialMapper.class}
)
public interface ProductVariantMapper {

    @Mapping(target = "quantity", ignore = true)
    ProductVariant requestToDomain(CreateProductVariantRequest request);

    @Mapping(target = "quantity", ignore = true)
    ProductVariant requestToDomain(UpdateProductVariantRequest request);

    ProductVariantResponse domainToResponse(ProductVariant domain);

    @Mapping(target = "quantity", ignore = true)
    void updateDomainFromRequest(UpdateProductVariantRequest request, @MappingTarget ProductVariant target);

    PageResult<ProductVariantResponse> listDomainToResponse(PageResult<ProductVariant> page);
}
