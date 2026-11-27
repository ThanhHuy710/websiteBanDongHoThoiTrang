package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.OrderDiscount;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderDiscountEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderDiscountEntityMapper {
    OrderDiscountEntity domainToEntity(OrderDiscount domain);
    OrderDiscount entityToDomain(OrderDiscountEntity entity);

    List<OrderDiscount> listEntityToDomain(List<OrderDiscountEntity> entities);
}
