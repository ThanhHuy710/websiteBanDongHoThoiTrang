package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.TransferSerialDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TransferSerialDetailJpaRepository extends JpaRepository<TransferSerialDetailEntity, String> {

    @Query("SELECT d FROM TransferSerialDetailEntity d WHERE d.transfer.id IN :transferTicketIds")
    List<TransferSerialDetailEntity> findByTransferTicketIdInAndDeletedAtIsNull(@Param("transferTicketIds") List<String> transferTicketIds);
}
