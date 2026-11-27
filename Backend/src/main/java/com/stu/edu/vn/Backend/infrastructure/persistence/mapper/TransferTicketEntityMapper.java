package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.TransferTicket;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.TransferTicketEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {TransferSerialDetailEntityMapper.class})
public interface TransferTicketEntityMapper {

    TransferTicket entityToDomain(TransferTicketEntity entity);

    TransferTicketEntity domainToEntity(TransferTicket domain);

    List<TransferTicket> listEntityToDomain(List<TransferTicketEntity> entities);
}
