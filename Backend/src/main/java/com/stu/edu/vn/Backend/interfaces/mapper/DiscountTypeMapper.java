package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.DiscountType;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountTypeResponse;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;

@Mapper(componentModel = "spring")
public interface DiscountTypeMapper {

    DiscountTypeResponse domainToResponse(DiscountType domain);

    PageResult<DiscountTypeResponse> listDomainToResponse(PageResult<DiscountType> page);
}
