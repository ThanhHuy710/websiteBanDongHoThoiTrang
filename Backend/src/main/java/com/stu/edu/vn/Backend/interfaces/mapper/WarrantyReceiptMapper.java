package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.WarrantyReceipt;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.CreateWarrantyClaimRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.WarrantyClaimResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {ElectronicWarrantyMapper.class, UserMapper.class}
)
public interface WarrantyReceiptMapper {

    @Mapping(source = "warrantyId", target = "warrantyId")
    WarrantyReceipt requestToDomain(CreateWarrantyClaimRequest request);

    WarrantyClaimResponse domainToResponse(WarrantyReceipt receipt);
}
