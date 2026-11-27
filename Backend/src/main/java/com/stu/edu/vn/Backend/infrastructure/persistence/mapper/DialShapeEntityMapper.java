package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.DialShape;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DialShapeEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DialShapeEntityMapper {

    DialShapeEntity domainToEntity(DialShape dialShape);

    DialShape entityToDomain(DialShapeEntity dialShapeEntity);

    List<DialShape> listEntityToDomain(List<DialShapeEntity> entities);
}
