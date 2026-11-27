package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.DialShape;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.CreateDialShapeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.DialShapeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.UpdateDialShapeRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DialShapeMapper {

    DialShape requestToDomain(CreateDialShapeRequest request);

    DialShapeResponse domainToResponse(DialShape dialShape);

    void updateDomainFromRequest(UpdateDialShapeRequest request, @MappingTarget DialShape dialShape);

    PageResult<DialShapeResponse> listDomainToResponse(PageResult<DialShape> page);
}
