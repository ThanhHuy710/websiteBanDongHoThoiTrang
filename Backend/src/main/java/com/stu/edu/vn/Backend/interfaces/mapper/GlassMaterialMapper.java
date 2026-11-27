package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.GlassMaterial;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.CreateGlassMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.GlassMaterialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.UpdateGlassMaterialRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GlassMaterialMapper {

    GlassMaterial requestToDomain(CreateGlassMaterialRequest request);

    GlassMaterialResponse domainToResponse(GlassMaterial glassMaterial);

    void updateDomainFromRequest(UpdateGlassMaterialRequest request, @MappingTarget GlassMaterial glassMaterial);

    PageResult<GlassMaterialResponse> listDomainToResponse(PageResult<GlassMaterial> page);
}
