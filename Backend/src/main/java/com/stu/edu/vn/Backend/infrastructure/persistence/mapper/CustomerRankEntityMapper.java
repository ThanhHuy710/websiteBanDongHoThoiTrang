package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.CustomerRank;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CustomerRankEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CustomerRankEntityMapper {

    CustomerRank entityToDomain(CustomerRankEntity entity);

    CustomerRankEntity domainToEntity(CustomerRank domain);

    List<CustomerRank> listEntityToDomain(List<CustomerRankEntity> entities);
}
