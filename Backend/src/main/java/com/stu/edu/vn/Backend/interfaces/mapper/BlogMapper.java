package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Blog;
import com.stu.edu.vn.Backend.interfaces.dto.blog.BlogResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.blog.BlogRequest;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface BlogMapper {
    BlogResponse domainToResponse(Blog domain);

    Blog requestToDomain(BlogRequest request);

    PageResult<BlogResponse> listDomainToResponse(PageResult<Blog> page);

    void updateDomainFromRequest(BlogRequest request, @MappingTarget Blog blog);
}
