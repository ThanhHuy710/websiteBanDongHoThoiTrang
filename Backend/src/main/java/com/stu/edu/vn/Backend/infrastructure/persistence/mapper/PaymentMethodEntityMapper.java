package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.PaymentMethod;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.PaymentMethodEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMethodEntityMapper {

    PaymentMethodEntity domainToEntity(PaymentMethod domain);

    PaymentMethod entityToDomain(PaymentMethodEntity entity);

    List<PaymentMethod> listEntityToDomain(List<PaymentMethodEntity> entities);
}
