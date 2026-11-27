package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ImportTicketDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ImportTicketDetailJpaRepository extends JpaRepository<ImportTicketDetailEntity, String> {

    @Query("SELECT d FROM ImportTicketDetailEntity d WHERE d.ticket.id IN :ticketIds")
    List<ImportTicketDetailEntity> findByImportTicketIdInAndDeletedAtIsNull(@Param("ticketIds") List<String> ticketIds);
}
