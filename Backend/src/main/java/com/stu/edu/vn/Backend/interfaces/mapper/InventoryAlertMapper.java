package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.LowStockAlert;
import com.stu.edu.vn.Backend.interfaces.dto.inventory.LowStockAlertResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryAlertMapper {

    LowStockAlertResponse domainToResponse(LowStockAlert alert);
}
