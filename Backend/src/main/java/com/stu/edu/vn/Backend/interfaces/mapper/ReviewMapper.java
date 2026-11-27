package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Review;
import com.stu.edu.vn.Backend.interfaces.dto.review.ReviewResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import java.util.List;
import java.util.stream.Collectors;
import org.mapstruct.MappingTarget;
import com.stu.edu.vn.Backend.interfaces.dto.review.ReviewRequest;

@Mapper(componentModel = "spring", uses = {UserMapper.class, ProductVariantMapper.class})
public interface ReviewMapper {

    ReviewResponse domainToResponse(Review review);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "variant", ignore = true)
    Review requestToDomain(ReviewRequest request);

    PageResult<ReviewResponse> listDomainToResponse(PageResult<Review> page);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "variant", ignore = true)
    void updateDomainFromRequest(ReviewRequest request, @MappingTarget Review review);
}
