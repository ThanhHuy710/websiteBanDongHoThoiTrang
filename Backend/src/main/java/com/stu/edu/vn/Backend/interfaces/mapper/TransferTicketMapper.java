package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.TransferSerialDetail;
import com.stu.edu.vn.Backend.domain.model.TransferTicket;
import com.stu.edu.vn.Backend.interfaces.dto.transferticket.TransferSerialDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.transferticket.TransferTicketResponse;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {
                WarehouseMapper.class,
                UserMapper.class,
                OrderSummaryMapper.class,
                InventorySerialMapper.class
        }
)
public interface TransferTicketMapper {
    TransferTicketResponse domainToResponse(TransferTicket domain);

    TransferSerialDetailResponse domainToResponse(TransferSerialDetail domain);

    PageResult<TransferTicketResponse> listDomainToResponse(PageResult<TransferTicket> page);
}
