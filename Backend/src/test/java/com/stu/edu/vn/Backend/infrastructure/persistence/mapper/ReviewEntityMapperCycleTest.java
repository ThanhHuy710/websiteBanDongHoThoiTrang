package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Review;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ReviewEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

class ReviewEntityMapperCycleTest {

    private final ReviewEntityMapper mapper = Mappers.getMapper(ReviewEntityMapper.class);

    @Test
    void entityToDomainStopsAtProductVariantsBackReference() {
        ProductEntity product = new ProductEntity();
        product.setId("product-1");

        ProductVariantEntity variant = new ProductVariantEntity();
        variant.setId("variant-1");
        variant.setProduct(product);
        product.getVariants().add(variant);

        ReviewEntity entity = new ReviewEntity();
        entity.setId("review-1");
        entity.setVariant(variant);

        Review result = mapper.entityToDomain(entity);

        assertThat(result.getVariant().getProduct().getId()).isEqualTo("product-1");
        assertThat(result.getVariant().getProduct().getVariants()).isEmpty();
    }
}
