package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductSummaryResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductSummaryMapper {
    ProductSummaryResponse domainToResponse(Product domain);
}
