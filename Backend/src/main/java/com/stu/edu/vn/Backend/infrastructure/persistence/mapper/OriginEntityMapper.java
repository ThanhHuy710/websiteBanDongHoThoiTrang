package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Origin;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OriginEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OriginEntityMapper {

    OriginEntity domainToEntity(Origin origin);

    Origin entityToDomain(OriginEntity originEntity);
    List<Origin> listEntityToDomain(List<OriginEntity> entities);
}
