package com.stu.edu.vn.Backend.interfaces.dto.transferticket;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CreateTransferTicketRequest {

    @NotNull(message = "Kho gửi không được để trống")
    private String sourceWarehouseId;

    @NotEmpty(message = "Danh sách Serial không được để trống")
    private List<String> serialIds;

    public CreateTransferTicketRequest() {}

    public CreateTransferTicketRequest(String sourceWarehouseId, List<String> serialIds) {
        this.sourceWarehouseId = sourceWarehouseId;
        this.serialIds = serialIds;
    }

    public String getFromWarehouseId() {
        return sourceWarehouseId;
    }

    public String getSourceWarehouseId() {
        return sourceWarehouseId;
    }

    public void setFromWarehouseId(String sourceWarehouseId) {
        this.sourceWarehouseId = sourceWarehouseId;
    }

    public void setSourceWarehouseId(String sourceWarehouseId) {
        this.sourceWarehouseId = sourceWarehouseId;
    }

    public List<String> getSerialIds() {
        return serialIds;
    }

    public void setSerialIds(List<String> serialIds) {
        this.serialIds = serialIds;
    }
}
