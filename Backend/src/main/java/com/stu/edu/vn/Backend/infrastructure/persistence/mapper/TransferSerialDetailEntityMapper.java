package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.TransferSerialDetail;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.TransferSerialDetailEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = InventorySerialEntityMapper.class)
public interface TransferSerialDetailEntityMapper {

    @Mapping(target = "transfer", ignore = true)
    @Mapping(target = "serial.variant.product.variants", ignore = true)
    @Mapping(target = "serial.importTicket.details", ignore = true)
    TransferSerialDetail entityToDomain(TransferSerialDetailEntity entity);

    @Mapping(target = "transfer", ignore = true)
    @Mapping(target = "serial.variant.product.variants", ignore = true)
    @Mapping(target = "serial.importTicket.details", ignore = true)
    TransferSerialDetailEntity domainToEntity(TransferSerialDetail domain);

    List<TransferSerialDetail> listEntityToDomain(List<TransferSerialDetailEntity> entities);
}
