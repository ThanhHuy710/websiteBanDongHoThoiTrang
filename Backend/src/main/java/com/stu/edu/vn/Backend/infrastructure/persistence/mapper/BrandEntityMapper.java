package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Brand;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BrandEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BrandEntityMapper {

    BrandEntity domainToEntity(Brand domain);

    Brand entityToDomain(BrandEntity entity);

    List<Brand> listEntityToDomain(List<BrandEntity> entities);
}
