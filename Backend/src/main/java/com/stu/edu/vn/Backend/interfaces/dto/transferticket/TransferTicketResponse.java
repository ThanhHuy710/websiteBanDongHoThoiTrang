package com.stu.edu.vn.Backend.interfaces.dto.transferticket;

import com.stu.edu.vn.Backend.domain.model.TransferStatus;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderSummaryResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.WarehouseResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class TransferTicketResponse {
    private String id;
    private WarehouseResponse sourceWarehouse;
    private WarehouseResponse destinationWarehouse;
    private TransferStatus status;
    private UserResponse admin;
    private OrderSummaryResponse order;
    private LocalDateTime createdAt;
    private List<TransferSerialDetailResponse> details;
}
