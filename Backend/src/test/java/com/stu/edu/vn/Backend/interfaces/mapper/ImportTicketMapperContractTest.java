package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.ImportTicket;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketCreateRequest;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

class ImportTicketMapperContractTest {

    private final ImportTicketMapper mapper = Mappers.getMapper(ImportTicketMapper.class);

    @Test
    void requestForeignKeysBecomeDomainReferences() {
        ImportTicketCreateRequest request = new ImportTicketCreateRequest();
        request.setSupplierId("supplier-1");
        request.setReceivingWarehouseId("warehouse-1");
        request.setAdminId("admin-1");

        ImportTicket result = mapper.requestToDomain(request);

        assertThat(result.getSupplierId()).isEqualTo("supplier-1");
        assertThat(result.getReceivingWarehouseId()).isEqualTo("warehouse-1");
        assertThat(result.getAdminId()).isEqualTo("admin-1");
    }
}
