package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.ImportTicket;

import java.util.Optional;

public interface ImportTicketRepository {

    PageResult<ImportTicket> findAll(int page, int size);

    Optional<ImportTicket> findById(String id);

    ImportTicket save(ImportTicket importTicket);

    void softDeleteById(String id);
}
