package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.interfaces.dto.branch.BranchResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = WarehouseMapper.class)
public interface BranchMapper {
    BranchResponse domainToResponse(Branch domain);

    PageResult<BranchResponse> listDomainToResponse(PageResult<Branch> page);
}
