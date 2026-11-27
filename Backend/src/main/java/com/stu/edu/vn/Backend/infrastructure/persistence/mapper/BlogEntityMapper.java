package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Blog;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BlogEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BlogEntityMapper {
    BlogEntity domainToEntity(Blog domain);

    Blog entityToDomain(BlogEntity entity);

    List<Blog> listEntityToDomain(List<BlogEntity> entities);
}
