package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderSummaryResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderSummaryMapper {
    OrderSummaryResponse domainToResponse(Order domain);
}
