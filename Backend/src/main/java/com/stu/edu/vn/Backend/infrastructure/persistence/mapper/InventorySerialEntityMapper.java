package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.InventorySerialEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventorySerialEntityMapper {

    @Mapping(target = "variant.product.variants", ignore = true)
    @Mapping(target = "importTicket.details", ignore = true)
    InventorySerial entityToDomain(InventorySerialEntity entity);

    @Mapping(target = "variant.product.variants", ignore = true)
    @Mapping(target = "importTicket.details", ignore = true)
    InventorySerialEntity domainToEntity(InventorySerial domain);

    List<InventorySerial> listEntityToDomain(List<InventorySerialEntity> entities);
}
