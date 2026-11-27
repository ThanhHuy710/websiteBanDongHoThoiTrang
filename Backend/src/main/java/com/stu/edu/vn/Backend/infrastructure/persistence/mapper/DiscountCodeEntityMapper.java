package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.DiscountCode;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DiscountCodeEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DiscountCodeEntityMapper {
    DiscountCodeEntity domainToEntity(DiscountCode domain);

    DiscountCode entityToDomain(DiscountCodeEntity entity);

    List<DiscountCode> listEntityToDomain(List<DiscountCodeEntity> entities);
}
