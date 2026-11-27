package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Supplier;
import com.stu.edu.vn.Backend.interfaces.dto.supplier.SupplierCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.supplier.SupplierResponse;
import com.stu.edu.vn.Backend.interfaces.dto.supplier.SupplierUpdateRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SupplierMapper {

    Supplier requestToDomain(SupplierCreateRequest request);

    SupplierResponse domainToResponse(Supplier domain);

    void updateDomainFromRequest(SupplierUpdateRequest request, @MappingTarget Supplier target);

    PageResult<SupplierResponse> listDomainToResponse(PageResult<Supplier> page);
}
