package com.stu.edu.vn.Backend.interfaces.dto.inventory;

import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductVariantResponse;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.WarehouseResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class InventorySerialResponse {
    private String id;
    private ProductVariantResponse variant;
    private WarehouseResponse warehouse;
    private String serialNumber;
    private InventorySerialStatus lifeCycleStatus;
    private LocalDateTime importedAt;
}
