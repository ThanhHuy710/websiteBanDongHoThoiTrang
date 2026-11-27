package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Warehouse;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarehouseEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WarehouseEntityMapper {

    WarehouseEntity domainToEntity(Warehouse domain);

    Warehouse entityToDomain(WarehouseEntity entity);

    List<Warehouse> listEntityToDomain(List<WarehouseEntity> entities);
}
