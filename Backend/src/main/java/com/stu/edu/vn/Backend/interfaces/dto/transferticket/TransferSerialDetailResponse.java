package com.stu.edu.vn.Backend.interfaces.dto.transferticket;

import com.stu.edu.vn.Backend.interfaces.dto.inventory.InventorySerialResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TransferSerialDetailResponse {
    private String id;
    private InventorySerialResponse serial;
}
