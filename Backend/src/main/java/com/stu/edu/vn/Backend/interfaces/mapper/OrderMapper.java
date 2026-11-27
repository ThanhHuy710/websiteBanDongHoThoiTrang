package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderResponse;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderUpdateRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
        componentModel = "spring",
        uses = {
                UserMapper.class,
                PaymentMethodMapper.class,
                BranchMapper.class,
                OrderDetailMapper.class
        }
)
public interface OrderMapper {

    Order requestToDomain(OrderCreateRequest request);

    OrderResponse domainToResponse(Order order);

    void updateDomainFromRequest(OrderUpdateRequest request, @MappingTarget Order order);

    PageResult<OrderResponse> listDomainToResponse(PageResult<Order> page);
}
