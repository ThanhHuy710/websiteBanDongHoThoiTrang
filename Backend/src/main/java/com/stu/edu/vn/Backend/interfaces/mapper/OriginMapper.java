package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Origin;
import com.stu.edu.vn.Backend.interfaces.dto.origin.CreateOriginRequest;
import com.stu.edu.vn.Backend.interfaces.dto.origin.OriginResponse;
import com.stu.edu.vn.Backend.interfaces.dto.origin.UpdateOriginRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OriginMapper {

    Origin requestToDomain(CreateOriginRequest request);

    OriginResponse domainToResponse(Origin origin);

    void updateDomainFromRequest(UpdateOriginRequest request, @MappingTarget Origin origin);

    PageResult<OriginResponse> listDomainToResponse(PageResult<Origin> page);
}
