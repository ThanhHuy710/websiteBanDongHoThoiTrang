package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.PaymentHistory;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.PaymentHistoryEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentHistoryEntityMapper {
    PaymentHistory entityToDomain(PaymentHistoryEntity entity);

    PaymentHistoryEntity domainToEntity(PaymentHistory domain);

    List<PaymentHistory> listEntityToDomain(List<PaymentHistoryEntity> entities);
}
