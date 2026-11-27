package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.StrapMaterial;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.StrapMaterialEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StrapMaterialEntityMapper {

    StrapMaterialEntity domainToEntity(StrapMaterial strapMaterial);

    StrapMaterial entityToDomain(StrapMaterialEntity strapMaterialEntity);

    List<StrapMaterial> listEntityToDomain(List<StrapMaterialEntity> entities);
}
