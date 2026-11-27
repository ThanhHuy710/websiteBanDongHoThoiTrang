package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.MovementType;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.MovementTypeEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MovementTypeEntityMapper {

    MovementTypeEntity domainToEntity(MovementType movementType);

    MovementType entityToDomain(MovementTypeEntity movementTypeEntity);

    List<MovementType> listEntityToDomain(List<MovementTypeEntity> entities);
}
