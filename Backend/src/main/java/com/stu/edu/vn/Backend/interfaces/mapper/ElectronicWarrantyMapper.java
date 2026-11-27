package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.CreateElectronicWarrantyRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.ElectronicWarrantyResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.UpdateElectronicWarrantyRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;

import org.mapstruct.Builder;

@Mapper(
        componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        uses = {UserMapper.class, InventorySerialMapper.class}
)
public interface ElectronicWarrantyMapper {

    ElectronicWarranty requestToDomain(CreateElectronicWarrantyRequest request);

    void updateDomainFromRequest(UpdateElectronicWarrantyRequest request, @MappingTarget ElectronicWarranty domain);

    @Mapping(target = "claimEligibilities", ignore = true)
    ElectronicWarrantyResponse domainToResponse(ElectronicWarranty domain);

    PageResult<ElectronicWarrantyResponse> listDomainToResponse(PageResult<ElectronicWarranty> page);
}
