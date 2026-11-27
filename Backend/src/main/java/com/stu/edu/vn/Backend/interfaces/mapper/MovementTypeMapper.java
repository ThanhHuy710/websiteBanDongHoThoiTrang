package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.MovementType;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.CreateMovementTypeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.MovementTypeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.UpdateMovementTypeRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MovementTypeMapper {

    MovementType requestToDomain(CreateMovementTypeRequest request);

    MovementTypeResponse domainToResponse(MovementType movementType);

    void updateDomainFromRequest(UpdateMovementTypeRequest request, @MappingTarget MovementType movementType);

    PageResult<MovementTypeResponse> listDomainToResponse(PageResult<MovementType> page);
}
