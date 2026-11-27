package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.OrderDetail;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderDetailEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {ProductVariantEntityMapper.class, InventorySerialEntityMapper.class}
)
public interface OrderDetailEntityMapper {

    @Mapping(target = "order", ignore = true)
    @Mapping(target = "variant.product.variants", ignore = true)
    @Mapping(target = "physicalSerial.variant.product.variants", ignore = true)
    @Mapping(target = "physicalSerial.importTicket.details", ignore = true)
    OrderDetail entityToDomain(OrderDetailEntity entity);

    @Mapping(target = "order", ignore = true)
    @Mapping(target = "variant.product.variants", ignore = true)
    @Mapping(target = "physicalSerial.variant.product.variants", ignore = true)
    @Mapping(target = "physicalSerial.importTicket.details", ignore = true)
    OrderDetailEntity domainToEntity(OrderDetail domain);

    List<OrderDetail> listEntityToDomain(List<OrderDetailEntity> entities);
}
