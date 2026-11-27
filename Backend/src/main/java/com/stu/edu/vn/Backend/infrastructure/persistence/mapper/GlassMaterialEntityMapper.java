package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.GlassMaterial;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.GlassMaterialEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GlassMaterialEntityMapper {

    GlassMaterialEntity domainToEntity(GlassMaterial glassMaterial);

    GlassMaterial entityToDomain(GlassMaterialEntity glassMaterialEntity);

    List<GlassMaterial> listEntityToDomain(List<GlassMaterialEntity> entities);
}
