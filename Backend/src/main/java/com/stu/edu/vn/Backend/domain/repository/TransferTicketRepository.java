package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.TransferTicket;
import com.stu.edu.vn.Backend.domain.model.TransferStatus;

import java.util.Optional;

public interface TransferTicketRepository {
    
    TransferTicket save(TransferTicket transfer);

    Optional<TransferTicket> findById(String id);

    PageResult<TransferTicket> findAll(String warehouseId, int page, int size);
    PageResult<TransferTicket> search(String warehouseId, TransferStatus status, String sortDirection, int page, int size);

}
