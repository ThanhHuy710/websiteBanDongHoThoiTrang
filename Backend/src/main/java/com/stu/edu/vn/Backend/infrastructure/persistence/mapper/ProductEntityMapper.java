package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = CategoryEntityMapper.class)
public interface ProductEntityMapper {

    Product entityToDomain(ProductEntity entity);

    ProductEntity domainToEntity(Product domain);

    @Mapping(target = "product", ignore = true)
    ProductVariant childEntityToDomain(ProductVariantEntity entity);

    @Mapping(target = "product", ignore = true)
    ProductVariantEntity childDomainToEntity(ProductVariant domain);

    List<Product> listEntityToDomain(List<ProductEntity> entities);
}
