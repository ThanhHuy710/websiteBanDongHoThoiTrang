package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.CartDetail;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CartDetailEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = ProductVariantEntityMapper.class)
public interface CartDetailEntityMapper {

    @Mapping(target = "cartId", source = "cart.id")
    CartDetail entityToDomain(CartDetailEntity entity);

    @Mapping(target = "cart.id", source = "cartId")
    CartDetailEntity domainToEntity(CartDetail domain);

    List<CartDetail> listEntityToDomain(List<CartDetailEntity> entities);
}
