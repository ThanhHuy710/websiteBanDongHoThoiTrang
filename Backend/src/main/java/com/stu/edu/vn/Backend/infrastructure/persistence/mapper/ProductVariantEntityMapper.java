package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductVariantEntityMapper {

    @Mapping(target = "product.variants", ignore = true)
    ProductVariant entityToDomain(ProductVariantEntity entity);

    @Mapping(target = "product.variants", ignore = true)
    ProductVariantEntity domainToEntity(ProductVariant domain);

    List<ProductVariant> listEntityToDomain(List<ProductVariantEntity> entities);
}
