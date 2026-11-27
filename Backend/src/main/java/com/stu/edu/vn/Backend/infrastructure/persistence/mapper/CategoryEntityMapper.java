package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Category;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryEntityMapper {

    @Mapping(source = "parent.id", target = "parentId")
    Category entityToDomain(CategoryEntity entity);

    @Mapping(source = "parentId", target = "parent.id")
    CategoryEntity domainToEntity(Category domain);

    List<Category> listEntityToDomain(List<CategoryEntity> entities);
}
