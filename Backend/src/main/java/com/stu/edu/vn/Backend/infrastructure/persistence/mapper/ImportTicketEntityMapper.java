package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.ImportTicket;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ImportTicketEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = ImportTicketDetailEntityMapper.class)
public interface ImportTicketEntityMapper {

    ImportTicket entityToDomain(ImportTicketEntity entity);

    ImportTicketEntity domainToEntity(ImportTicket domain);

    List<ImportTicket> listEntityToDomain(List<ImportTicketEntity> entities);
}
