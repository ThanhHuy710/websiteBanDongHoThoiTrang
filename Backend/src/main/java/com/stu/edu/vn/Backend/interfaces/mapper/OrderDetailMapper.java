package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.OrderDetail;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderDetailCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderDetailResponse;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {ProductVariantMapper.class, InventorySerialMapper.class}
)
public interface OrderDetailMapper {

    OrderDetail requestToDomain(OrderDetailCreateRequest request);

    OrderDetailResponse domainToResponse(OrderDetail detail);

    PageResult<OrderDetailResponse> listDomainToResponse(PageResult<OrderDetail> page);
}
