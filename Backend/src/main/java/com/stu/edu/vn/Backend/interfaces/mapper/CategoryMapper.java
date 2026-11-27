package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Category;
import com.stu.edu.vn.Backend.interfaces.dto.category.CategoryResponse;
import com.stu.edu.vn.Backend.interfaces.dto.category.CreateCategoryRequest;
import com.stu.edu.vn.Backend.interfaces.dto.category.UpdateCategoryRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    Category requestToDomain(CreateCategoryRequest request);

    void updateDomainFromRequest(UpdateCategoryRequest request, @MappingTarget Category category);

    CategoryResponse domainToResponse(Category category);
}
