package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.ImportTicket;
import com.stu.edu.vn.Backend.domain.model.ImportTicketDetail;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportDetailRequest;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketResponse;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                SupplierMapper.class,
                WarehouseMapper.class,
                UserMapper.class,
                ProductVariantMapper.class
        }
)
public interface ImportTicketMapper {

    ImportTicket requestToDomain(ImportTicketCreateRequest request);

    ImportTicketDetail requestToDomain(ImportDetailRequest request);

    ImportTicketResponse domainToResponse(ImportTicket domain);

    ImportTicketDetailResponse domainToResponse(ImportTicketDetail domain);

    PageResult<ImportTicketResponse> listDomainToResponse(PageResult<ImportTicket> page);
}
