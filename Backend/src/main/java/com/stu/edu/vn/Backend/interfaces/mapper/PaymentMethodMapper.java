package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.PaymentMethod;
import com.stu.edu.vn.Backend.interfaces.dto.payment.PaymentMethodResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMethodMapper {
    PaymentMethodResponse domainToResponse(PaymentMethod domain);
}
