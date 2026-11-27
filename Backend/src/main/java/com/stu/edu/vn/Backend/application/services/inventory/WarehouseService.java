package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.domain.model.Warehouse;
import com.stu.edu.vn.Backend.domain.repository.WarehouseRepository;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.WarehouseResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.stu.edu.vn.Backend.infrastructure.persistence.repository.ProductVariantJpaRepository;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.warehouse.InventoryItemResponse;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity;

import java.util.List;
import java.util.stream.Collectors;

// Cung cấp danh sách kho và tồn kho chi tiết theo kho.
@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;
    private final ProductVariantJpaRepository productVariantJpaRepository;

    @Transactional(readOnly = true)
    // Lấy toàn bộ kho đang hoạt động.
    public List<WarehouseResponse> getAllWarehouses() {
        return warehouseRepository.findAll().stream()
                .map(warehouseMapper::domainToResponse)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    // Tra cứu tồn kho trong một kho theo từ khóa và phân trang.
    public PageResult<InventoryItemResponse> getInventoryByWarehouse(String warehouseId, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> resultPage = productVariantJpaRepository.findInventoryByWarehouse(warehouseId, keyword, pageable);

        List<InventoryItemResponse> items = resultPage.getContent().stream().map(row -> {
            ProductVariantEntity pv = (ProductVariantEntity) row[0];
            long count = (long) row[1];
            
            return InventoryItemResponse.builder()
                    .variantId(pv.getId())
                    .productName(pv.getProduct() != null ? pv.getProduct().getName() : "")
                    .brandName(pv.getProduct() != null && pv.getProduct().getBrand() != null ? pv.getProduct().getBrand().getName() : "")
                    .sku(pv.getSku())
                    .colorScheme(pv.getColorScheme())
                    .strapMaterialName(pv.getStrapMaterial() != null ? pv.getStrapMaterial().getName() : "")
                    .imageUrl(pv.getImageUrl())
                    .stockQuantity(count)
                    .build();
        }).collect(Collectors.toList());

        return new PageResult<>(
                items,
                resultPage.getNumber(),
                resultPage.getTotalPages(),
                resultPage.getTotalElements()
        );
    }
}
