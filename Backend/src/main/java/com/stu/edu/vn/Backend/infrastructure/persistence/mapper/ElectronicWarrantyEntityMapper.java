package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ElectronicWarrantyEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import org.mapstruct.Builder;

@Mapper(
        componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        uses = InventorySerialEntityMapper.class
)
public interface ElectronicWarrantyEntityMapper {

    @Mapping(target = "serial.variant.product.variants", ignore = true)
    @Mapping(target = "serial.importTicket.details", ignore = true)
    ElectronicWarranty entityToDomain(ElectronicWarrantyEntity entity);

    @Mapping(target = "serial.variant.product.variants", ignore = true)
    @Mapping(target = "serial.importTicket.details", ignore = true)
    ElectronicWarrantyEntity domainToEntity(ElectronicWarranty domain);

    List<ElectronicWarranty> listEntityToDomain(List<ElectronicWarrantyEntity> entities);
}
