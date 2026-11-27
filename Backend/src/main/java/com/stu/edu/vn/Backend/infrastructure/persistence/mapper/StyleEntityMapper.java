package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Style;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.StyleEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StyleEntityMapper {

    StyleEntity domainToEntity(Style style);

    Style entityToDomain(StyleEntity styleEntity);

    List<Style> listEntityToDomain(List<StyleEntity> entities);
}
