package com.stu.edu.vn.Backend.interfaces.dto.importticket;

import com.stu.edu.vn.Backend.interfaces.dto.supplier.SupplierResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.WarehouseResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ImportTicketResponse {
    private String id;
    private SupplierResponse supplier;
    private WarehouseResponse receivingWarehouse;
    private UserResponse admin;
    private BigDecimal totalAmount;
    private LocalDateTime importDate;
    private String note;
    private List<ImportTicketDetailResponse> details;
}
