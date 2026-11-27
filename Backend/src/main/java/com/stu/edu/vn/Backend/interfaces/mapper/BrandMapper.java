package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Brand;
import com.stu.edu.vn.Backend.interfaces.dto.brand.CreateBrandRequest;
import com.stu.edu.vn.Backend.interfaces.dto.brand.BrandResponse;
import com.stu.edu.vn.Backend.interfaces.dto.brand.UpdateBrandRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = OriginMapper.class)
public interface BrandMapper {

    Brand requestToDomain(CreateBrandRequest request);

    BrandResponse domainToResponse(Brand brand);

    void updateDomainFromRequest(UpdateBrandRequest request, @MappingTarget Brand brand);

    PageResult<BrandResponse> listDomainToResponse(PageResult<Brand> page);
}
