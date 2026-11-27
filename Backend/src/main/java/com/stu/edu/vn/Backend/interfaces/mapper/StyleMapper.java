package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Style;
import com.stu.edu.vn.Backend.interfaces.dto.style.CreateStyleRequest;
import com.stu.edu.vn.Backend.interfaces.dto.style.StyleResponse;
import com.stu.edu.vn.Backend.interfaces.dto.style.UpdateStyleRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StyleMapper {

    Style requestToDomain(CreateStyleRequest request);

    StyleResponse domainToResponse(Style style);

    void updateDomainFromRequest(UpdateStyleRequest request, @MappingTarget Style style);

    PageResult<StyleResponse> listDomainToResponse(PageResult<Style> page);
}
