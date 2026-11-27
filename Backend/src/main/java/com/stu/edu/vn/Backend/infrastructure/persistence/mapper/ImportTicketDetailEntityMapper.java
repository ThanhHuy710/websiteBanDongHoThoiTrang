package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.ImportTicketDetail;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ImportTicketDetailEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = ProductVariantEntityMapper.class)
public interface ImportTicketDetailEntityMapper {

    @Mapping(target = "ticket", ignore = true)
    @Mapping(target = "variant.product.variants", ignore = true)
    ImportTicketDetail entityToDomain(ImportTicketDetailEntity entity);

    @Mapping(target = "ticket", ignore = true)
    @Mapping(target = "variant.product.variants", ignore = true)
    ImportTicketDetailEntity domainToEntity(ImportTicketDetail domain);

    List<ImportTicketDetail> listEntityToDomain(List<ImportTicketDetailEntity> entities);
}
