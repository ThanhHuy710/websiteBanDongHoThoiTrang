package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ImportTicketEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ImportTicketJpaRepository extends JpaRepository<ImportTicketEntity, String> {

    Page<ImportTicketEntity> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<ImportTicketEntity> findByIdAndDeletedAtIsNull(String id);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE ImportTicketEntity it SET it.deletedAt = CURRENT_TIMESTAMP WHERE it.id = :id")
    void softDeleteById(@Param("id") String id);
}
