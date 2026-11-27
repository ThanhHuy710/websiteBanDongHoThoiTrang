package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.model.LowStockAlert;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import com.stu.edu.vn.Backend.domain.common.PageResult;

public interface InventorySerialRepository {

    Optional<InventorySerial> findById(String id);

    Optional<InventorySerial> findBySerialNumber(String serialNumber);

    InventorySerial save(InventorySerial serial);

    List<InventorySerial> saveAll(List<InventorySerial> serials);

    List<InventorySerial> findAllBySerialNumbers(List<String> serialNumbers);

    List<InventorySerial> findAllBySerialNumbersWithLock(List<String> serialNumbers);

    long countByVariantIdAndStatus(String variantId, InventorySerialStatus status);

    List<InventorySerial> findAvailableByVariantAndWarehouse(String variantId, String warehouseId, InventorySerialStatus status);

    List<InventorySerial> findAvailableBySkuAndWarehouse(String sku, String warehouseId, InventorySerialStatus status);

    Map<String, Long> countStockGroupedByWarehouse(String variantId, InventorySerialStatus status);

    List<InventorySerial> findAllByIds(List<String> ids);

    List<InventorySerial> findAllByIdsWithLock(List<String> ids);

    List<InventorySerial> findByVariantIdAndStatus(String variantId, InventorySerialStatus status);

    PageResult<InventorySerial> findAllAdvanced(
            String branchId,
            InventorySerialStatus status,
            String sortDir,
            int page,
            int size);

    PageResult<LowStockAlert> findLowStockAlerts(int page, int size);

    void softDeleteById(String id);
}
