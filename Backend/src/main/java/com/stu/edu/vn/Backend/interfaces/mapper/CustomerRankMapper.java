package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.CustomerRank;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.CustomerRankResponse;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.CreateCustomerRankRequest;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.UpdateCustomerRankRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerRankMapper {

    CustomerRank requestToDomain(CreateCustomerRankRequest request);

    void updateDomainFromRequest(UpdateCustomerRankRequest request, @MappingTarget CustomerRank customerRank);

    CustomerRankResponse domainToResponse(CustomerRank customerRank);
}
