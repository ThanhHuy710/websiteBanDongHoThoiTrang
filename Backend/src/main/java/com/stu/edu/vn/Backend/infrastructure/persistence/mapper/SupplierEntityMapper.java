package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Supplier;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.SupplierEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SupplierEntityMapper {

    SupplierEntity domainToEntity(Supplier domain);

    Supplier entityToDomain(SupplierEntity entity);

    List<Supplier> listEntityToDomain(List<SupplierEntity> entities);
}
