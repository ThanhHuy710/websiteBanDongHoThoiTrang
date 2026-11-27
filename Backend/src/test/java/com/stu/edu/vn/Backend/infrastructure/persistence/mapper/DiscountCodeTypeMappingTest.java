package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.DiscountCode;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DiscountCodeEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.DiscountTypeEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiscountCodeTypeMappingTest {

    private final DiscountCodeEntityMapper mapper =
            Mappers.getMapper(DiscountCodeEntityMapper.class);

    @Test
    void entityTypeIsMappedToTheCanonicalDomainProperty() {
        DiscountTypeEntity type = new DiscountTypeEntity();
        type.setId("type-1");
        type.setCode("PERCENTAGE_MIN_ORDER");
        type.setName("Percentage");

        DiscountCodeEntity entity = new DiscountCodeEntity();
        entity.setId("discount-1");
        entity.setCode("SAVE10");
        entity.setType(type);

        DiscountCode domain = mapper.entityToDomain(entity);

        assertThat(domain.getType()).isNotNull();
        assertThat(domain.getType().getCode()).isEqualTo("PERCENTAGE_MIN_ORDER");
    }

    @Test
    void applicationValidationUsesTheSameCanonicalType() {
        DiscountCode discount = mapper.entityToDomain(validEntity());

        assertThatThrownBy(() -> discount.validateForApplication(
                BigDecimal.valueOf(500_000),
                LocalDate.now()
        )).isInstanceOf(BusinessException.class);
    }

    private DiscountCodeEntity validEntity() {
        DiscountTypeEntity type = new DiscountTypeEntity();
        type.setId("type-1");
        type.setCode("PERCENTAGE_MIN_ORDER");

        DiscountCodeEntity entity = new DiscountCodeEntity();
        entity.setId("discount-1");
        entity.setCode("SAVE10");
        entity.setType(type);
        entity.setStartDate(LocalDate.now().minusDays(1));
        entity.setEndDate(LocalDate.now().plusDays(1));
        entity.setMinOrderValue(BigDecimal.valueOf(1_000_000));
        entity.setDiscountValue(BigDecimal.TEN);
        return entity;
    }
}
