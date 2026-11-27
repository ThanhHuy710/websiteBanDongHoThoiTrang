package com.stu.edu.vn.Backend.interfaces.dto.transferticket;

import com.stu.edu.vn.Backend.domain.model.TransferStatus;
import lombok.Data;

@Data
public class TransferTicketSearchRequest {
    private TransferStatus status;
    private String sortDirection; // ASC or DESC
}
