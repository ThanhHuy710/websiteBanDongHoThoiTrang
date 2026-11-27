package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.WatchType;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WatchTypeEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WatchTypeEntityMapper {

    WatchTypeEntity domainToEntity(WatchType watchType);

    WatchType entityToDomain(WatchTypeEntity watchTypeEntity);

    List<WatchType> listEntityToDomain(List<WatchTypeEntity> entities);
}
