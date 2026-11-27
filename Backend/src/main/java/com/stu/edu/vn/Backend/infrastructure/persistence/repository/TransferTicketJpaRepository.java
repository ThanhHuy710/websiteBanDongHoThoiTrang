package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.TransferTicketEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TransferTicketJpaRepository extends JpaRepository<TransferTicketEntity, String> {

    @Query("SELECT it FROM TransferTicketEntity it WHERE " +
           "(:warehouseId IS NULL OR it.sourceWarehouse.id = :warehouseId OR it.destinationWarehouse.id = :warehouseId) AND " +
           "it.deletedAt IS NULL")
    Page<TransferTicketEntity> findAllByWarehouseAndDeletedAtIsNull(@Param("warehouseId") String warehouseId, Pageable pageable);

    Optional<TransferTicketEntity> findByIdAndDeletedAtIsNull(String id);

    @Query("SELECT it FROM TransferTicketEntity it WHERE " +
           "(:warehouseId IS NULL OR it.sourceWarehouse.id = :warehouseId OR it.destinationWarehouse.id = :warehouseId) AND " +
           "(:status IS NULL OR it.status = :status) AND " +
           "(:startDate IS NULL OR it.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR it.createdAt <= :endDate) AND " +
           "it.deletedAt IS NULL")
    Page<TransferTicketEntity> searchTransfers(@Param("warehouseId") String warehouseId, 
                                                  @Param("status") com.stu.edu.vn.Backend.domain.model.TransferStatus status, 
                                                  @Param("startDate") java.time.LocalDateTime startDate, 
                                                  @Param("endDate") java.time.LocalDateTime endDate, 
                                                  Pageable pageable);
}
