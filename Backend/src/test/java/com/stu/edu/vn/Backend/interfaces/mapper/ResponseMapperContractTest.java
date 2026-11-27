package com.stu.edu.vn.Backend.interfaces.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.model.Warehouse;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.ElectronicWarrantyResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        ResponseMapperContractTest.MapperTestConfiguration.class,
        ElectronicWarrantyMapperImpl.class,
        UserMapperImpl.class,
        CustomerRankMapperImpl.class,
        BranchMapperImpl.class,
        WarehouseMapperImpl.class,
        InventorySerialMapperImpl.class,
        ProductVariantMapperImpl.class,
        ProductSummaryMapperImpl.class,
        StrapMaterialMapperImpl.class
})
class ResponseMapperContractTest {

    @Autowired
    private ElectronicWarrantyMapper electronicWarrantyMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Configuration
    static class MapperTestConfiguration {

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().findAndRegisterModules();
        }
    }

    @Test
    void warrantyMapsNestedResponsesInOneCallWithoutBackReferences() throws Exception {
        User buyer = new User();
        buyer.setId("user-1");
        buyer.setUsername("buyer");
        buyer.setFullName("Safe Buyer");
        buyer.setAvatarUrl("avatar.png");
        buyer.setEmail("private@example.com");
        buyer.setKeycloakUuid("private-keycloak-id");

        Product product = new Product();
        product.setId("product-1");
        product.setName("Automatic Watch");

        ProductVariant variant = new ProductVariant();
        variant.setId("variant-1");
        variant.setSku("SKU-001");
        variant.setProduct(product);
        product.setVariants(List.of(variant));

        Warehouse warehouse = new Warehouse();
        warehouse.setId("warehouse-1");
        warehouse.setName("Main warehouse");

        InventorySerial serial = new InventorySerial();
        serial.setId("serial-1");
        serial.setVariant(variant);
        serial.setWarehouse(warehouse);
        serial.setSerialNumber("SN-001");
        serial.setLifeCycleStatus(InventorySerialStatus.SOLD);

        ElectronicWarranty warranty = new ElectronicWarranty();
        warranty.setId("warranty-1");
        warranty.setBuyerUser(buyer);
        warranty.setSerial(serial);
        warranty.setActivationDate(LocalDate.of(2026, 7, 29));
        warranty.setExpirationDate(LocalDate.of(2028, 7, 29));

        ElectronicWarrantyResponse response =
                electronicWarrantyMapper.domainToResponse(warranty);

        assertThat(response.getBuyerUser().getId()).isEqualTo("user-1");
        assertThat(response.getSerial().getVariant().getProduct().getName())
                .isEqualTo("Automatic Watch");
        assertThat(response.getSerial().getWarehouse().getName())
                .isEqualTo("Main warehouse");

        JsonNode json = objectMapper.valueToTree(response);
        assertThat(json.at("/buyerUser/email").isMissingNode()).isTrue();
        assertThat(json.at("/buyerUser/keycloakUuid").isMissingNode()).isTrue();
        assertThat(json.at("/serial/variant/product/variants").isMissingNode()).isTrue();
        assertThat(objectMapper.writeValueAsString(response)).contains("\"SN-001\"");
    }
}
