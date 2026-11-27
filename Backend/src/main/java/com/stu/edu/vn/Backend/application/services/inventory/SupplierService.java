package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.Supplier;
import com.stu.edu.vn.Backend.domain.repository.SupplierRepository;
import com.stu.edu.vn.Backend.interfaces.dto.supplier.SupplierCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.supplier.SupplierResponse;
import com.stu.edu.vn.Backend.interfaces.dto.supplier.SupplierUpdateRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.SupplierMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

// Quản lý thông tin nhà cung cấp phục vụ nhập hàng.
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    @Transactional(readOnly = true)
    // Lấy danh sách nhà cung cấp theo phân trang.
    public PageResult<SupplierResponse> getAllSuppliers(int page, int size) {
        PageResult<Supplier> pageResult = supplierRepository.findAll(page, size);
        return new PageResult<>(
                pageResult.getData().stream().map(supplierMapper::domainToResponse).toList(),
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    // Tìm nhà cung cấp theo từ khóa và phân trang.
    public PageResult<SupplierResponse> searchSuppliers(String keyword, int page, int size) {
        PageResult<Supplier> pageResult = supplierRepository.searchSuppliers(keyword, page, size);
        return new PageResult<>(
                pageResult.getData().stream().map(supplierMapper::domainToResponse).toList(),
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    // Lấy chi tiết nhà cung cấp theo mã.
    public SupplierResponse getSupplierById(String id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUPPLIER_NOT_FOUND));
        return supplierMapper.domainToResponse(supplier);
    }

    @Transactional
    // Tạo nhà cung cấp mới từ request hợp lệ.
    public SupplierResponse createSupplier(SupplierCreateRequest request) {
        Supplier supplier = supplierMapper.requestToDomain(request);
        supplier.setId(UUID.randomUUID().toString());
        supplier.validate();
        supplier = supplierRepository.save(supplier);
        return supplierMapper.domainToResponse(supplier);
    }

    @Transactional
    // Cập nhật thông tin nhà cung cấp hiện có.
    public SupplierResponse updateSupplier(String id, SupplierUpdateRequest request) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUPPLIER_NOT_FOUND));
        
        supplierMapper.updateDomainFromRequest(request, supplier);
        supplier.validate();
        supplier = supplierRepository.save(supplier);
        return supplierMapper.domainToResponse(supplier);
    }

    @Transactional
    // Xóa mềm nhà cung cấp theo mã.
    public void deleteSupplier(String id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUPPLIER_NOT_FOUND));
        supplier.setDeletedAt(LocalDateTime.now());
        supplierRepository.save(supplier);
    }
}
