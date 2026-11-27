package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {OrderDetailEntityMapper.class})
public interface OrderEntityMapper {

    Order entityToDomain(OrderEntity entity);


    OrderEntity domainToEntity(Order domain);

    List<Order> listEntityToDomain(List<OrderEntity> entities);
}
