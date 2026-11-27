package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.WarrantyReceiptEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface WarrantyReceiptJpaRepository extends JpaRepository<WarrantyReceiptEntity, String> {

    @Query("""
            SELECT wr
            FROM WarrantyReceiptEntity wr
            JOIN wr.warranty warranty
            JOIN warranty.buyerUser buyer
            JOIN warranty.serial serial
            WHERE wr.deletedAt IS NULL
              AND (:status IS NULL OR wr.processingStatus = :status)
              AND EXISTS (
                    SELECT od.id
                    FROM OrderDetailEntity od
                    WHERE od.physicalSerial = serial
                      AND od.order.branch.id = :branchId
                      AND od.deletedAt IS NULL
                      AND od.order.deletedAt IS NULL
              )
              AND (
                    :search IS NULL OR :search = ''
                    OR LOWER(buyer.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(serial.serialNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(wr.defectDescription) LIKE LOWER(CONCAT('%', :search, '%'))
              )
            """)
    Page<WarrantyReceiptEntity> search(
            @Param("search") String search,
            @Param("status") WarrantyProcessingStatus status,
            @Param("branchId") String branchId,
            Pageable pageable
    );

    @Query("""
            SELECT wr
            FROM WarrantyReceiptEntity wr
            JOIN wr.warranty warranty
            JOIN warranty.serial serial
            WHERE wr.id = :id
              AND wr.deletedAt IS NULL
              AND EXISTS (
                    SELECT od.id
                    FROM OrderDetailEntity od
                    WHERE od.physicalSerial = serial
                      AND od.order.branch.id = :branchId
                      AND od.deletedAt IS NULL
                      AND od.order.deletedAt IS NULL
              )
            """)
    Optional<WarrantyReceiptEntity> findByIdAndBranchId(
            @Param("id") String id,
            @Param("branchId") String branchId
    );

    @Query("""
            SELECT DISTINCT od.order.branch.id
            FROM ElectronicWarrantyEntity warranty,
                 OrderDetailEntity od
            WHERE warranty.id = :warrantyId
              AND od.physicalSerial = warranty.serial
              AND od.deletedAt IS NULL
              AND od.order.deletedAt IS NULL
              AND od.order.branch IS NOT NULL
            """)
    Optional<String> findSaleBranchIdByWarrantyId(@Param("warrantyId") String warrantyId);

    @Query("""
            SELECT wr
            FROM WarrantyReceiptEntity wr
            JOIN wr.warranty warranty
            WHERE wr.deletedAt IS NULL
              AND warranty.buyerUser.id = :userId
            ORDER BY wr.receiptDate DESC
            """)
    Page<WarrantyReceiptEntity> findByBuyerUserId(
            @Param("userId") String userId,
            Pageable pageable
    );

    Optional<WarrantyReceiptEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByWarranty_IdAndProcessingStatusInAndDeletedAtIsNull(
            String warrantyId,
            Collection<WarrantyProcessingStatus> statuses
    );

    boolean existsByOutboundTrackingCode(String outboundTrackingCode);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE WarrantyReceiptEntity wr SET wr.deletedAt = CURRENT_TIMESTAMP WHERE wr.id = :id")
    void softDeleteById(@Param("id") String id);
}
