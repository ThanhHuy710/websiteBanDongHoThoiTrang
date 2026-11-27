package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Review;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ReviewEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewEntityMapper {
    @Mapping(target = "variant.product.variants", ignore = true)
    ReviewEntity domainToEntity(Review domain);
    
    @Mapping(target = "variant.product.variants", ignore = true)
    Review entityToDomain(ReviewEntity entity);

    List<Review> listEntityToDomain(List<ReviewEntity> entities);
}
