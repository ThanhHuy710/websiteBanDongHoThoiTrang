package com.stu.edu.vn.Backend.infrastructure.persistence.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;

class GeneratedIdentityContractTest {

    @Test
    void orderAndTransferAggregatesUseJpaGeneratedUuidIds() throws Exception {
        assertGeneratedUuidId(OrderEntity.class);
        assertGeneratedUuidId(OrderDetailEntity.class);
        assertGeneratedUuidId(TransferTicketEntity.class);
        assertGeneratedUuidId(TransferSerialDetailEntity.class);
        assertGeneratedUuidId(ProductEntity.class);
        assertGeneratedUuidId(ProductVariantEntity.class);
        assertGeneratedUuidId(ImportTicketEntity.class);
        assertGeneratedUuidId(ImportTicketDetailEntity.class);
        assertGeneratedUuidId(InventorySerialEntity.class);
    }

    @Test
    void newEntitiesStartWithoutAnApplicationAssignedId() {
        assertThat(new OrderEntity().getId()).isNull();
        assertThat(new OrderDetailEntity().getId()).isNull();
        assertThat(new TransferTicketEntity().getId()).isNull();
        assertThat(new TransferSerialDetailEntity().getId()).isNull();
        assertThat(new ProductEntity().getId()).isNull();
        assertThat(new ProductVariantEntity().getId()).isNull();
        assertThat(new ImportTicketEntity().getId()).isNull();
        assertThat(new ImportTicketDetailEntity().getId()).isNull();
        assertThat(new InventorySerialEntity().getId()).isNull();
    }

    private void assertGeneratedUuidId(Class<?> entityType) throws Exception {
        Field id = entityType.getDeclaredField("id");
        GeneratedValue generatedValue = id.getAnnotation(GeneratedValue.class);

        assertThat(id.isAnnotationPresent(Id.class)).isTrue();
        assertThat(generatedValue).isNotNull();
        assertThat(generatedValue.strategy()).isEqualTo(GenerationType.UUID);
    }
}
