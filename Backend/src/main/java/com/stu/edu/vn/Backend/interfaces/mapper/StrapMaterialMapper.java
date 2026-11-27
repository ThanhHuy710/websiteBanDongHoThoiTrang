package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.StrapMaterial;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.CreateStrapMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.StrapMaterialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.UpdateStrapMaterialRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StrapMaterialMapper {

    StrapMaterial requestToDomain(CreateStrapMaterialRequest request);

    StrapMaterialResponse domainToResponse(StrapMaterial strapMaterial);

    void updateDomainFromRequest(UpdateStrapMaterialRequest request, @MappingTarget StrapMaterial strapMaterial);

    PageResult<StrapMaterialResponse> listDomainToResponse(PageResult<StrapMaterial> page);
}
