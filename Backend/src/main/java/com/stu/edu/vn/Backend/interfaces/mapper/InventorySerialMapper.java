package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.interfaces.dto.inventory.InventorySerialResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {ProductVariantMapper.class, WarehouseMapper.class}
)
public interface InventorySerialMapper {
    @Mapping(source = "importTicket.importDate", target = "importedAt")
    InventorySerialResponse domainToResponse(InventorySerial domain);
}
