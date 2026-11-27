package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = CustomerRankEntityMapper.class)
public interface UserEntityMapper {

    User entityToDomain(UserEntity entity);

    UserEntity domainToEntity(User domain);

    List<User> listEntityToDomain(List<UserEntity> entities);
}
