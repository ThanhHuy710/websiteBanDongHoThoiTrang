package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import com.stu.edu.vn.Backend.domain.model.WarrantyReceipt;

import java.util.Collection;
import java.util.Optional;

public interface WarrantyReceiptRepository {

    PageResult<WarrantyReceipt> findAll(
            String search,
            WarrantyProcessingStatus status,
            String sortDir,
            String branchId,
            int page,
            int size
    );

    PageResult<WarrantyReceipt> findByBuyerUserId(String userId, int page, int size);

    Optional<WarrantyReceipt> findById(String id);

    Optional<WarrantyReceipt> findByIdAndBranchId(String id, String branchId);

    Optional<String> findSaleBranchIdByWarrantyId(String warrantyId);

    boolean existsByWarrantyIdAndStatusIn(
            String warrantyId,
            Collection<WarrantyProcessingStatus> statuses
    );

    boolean existsByOutboundTrackingCode(String outboundTrackingCode);

    WarrantyReceipt save(WarrantyReceipt receipt);

    void softDeleteById(String id);
}
