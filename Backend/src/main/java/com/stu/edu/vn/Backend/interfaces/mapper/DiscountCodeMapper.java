package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.DiscountCode;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountCodeUpdateRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = DiscountTypeMapper.class)
public interface DiscountCodeMapper {
    @Mapping(target = "type", ignore = true)
    DiscountCode requestToDomain(DiscountCodeCreateRequest request);

    DiscountCodeResponse domainToResponse(DiscountCode domain);

    @Mapping(target = "type", ignore = true)
    void updateDomainFromRequest(DiscountCodeUpdateRequest request, @MappingTarget DiscountCode target);

    PageResult<DiscountCodeResponse> listDomainToResponse(PageResult<DiscountCode> page);
}
