package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.WatchType;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.CreateWatchTypeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.WatchTypeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.UpdateWatchTypeRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface WatchTypeMapper {

    WatchType requestToDomain(CreateWatchTypeRequest request);

    WatchTypeResponse domainToResponse(WatchType watchType);

    void updateDomainFromRequest(UpdateWatchTypeRequest request, @MappingTarget WatchType watchType);

    PageResult<WatchTypeResponse> listDomainToResponse(PageResult<WatchType> page);
}
