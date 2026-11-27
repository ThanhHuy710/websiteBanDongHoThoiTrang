package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Warehouse;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.WarehouseResponse;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;

@Mapper(componentModel = "spring")
public interface WarehouseMapper {
    WarehouseResponse domainToResponse(Warehouse domain);

    PageResult<WarehouseResponse> listDomainToResponse(PageResult<Warehouse> page);
}
