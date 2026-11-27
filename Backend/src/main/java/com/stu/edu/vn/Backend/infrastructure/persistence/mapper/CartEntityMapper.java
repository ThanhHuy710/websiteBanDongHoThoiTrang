package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Cart;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CartEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = CartDetailEntityMapper.class)
public interface CartEntityMapper {

    Cart entityToDomain(CartEntity entity);

    CartEntity domainToEntity(Cart domain);

    List<Cart> listEntityToDomain(List<CartEntity> entities);
}
