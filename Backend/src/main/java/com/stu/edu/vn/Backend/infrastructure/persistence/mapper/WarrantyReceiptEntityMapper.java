package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.WarrantyReceipt;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarrantyReceiptEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WarrantyReceiptEntityMapper {

    @Mapping(source = "warranty.id", target = "warrantyId")
    @Mapping(source = "receiverStaff.id", target = "receiverStaffId")
    @Mapping(target = "warranty", ignore = true)
    @Mapping(target = "receiverStaff", ignore = true)
    WarrantyReceipt entityToDomain(WarrantyReceiptEntity entity);

    @Mapping(source = "warrantyId", target = "warranty.id")
    @Mapping(source = "receiverStaffId", target = "receiverStaff.id")
    WarrantyReceiptEntity domainToEntity(WarrantyReceipt domain);

    List<WarrantyReceipt> listEntityToDomain(List<WarrantyReceiptEntity> entities);
}
