package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.Cart;
import com.stu.edu.vn.Backend.domain.model.CartDetail;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartItemRequest;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class, ProductVariantMapper.class})
public interface CartMapper {

    CartResponse domainToResponse(Cart cart);

    CartDetailResponse domainToResponse(CartDetail detail);

    CartDetail requestToDomain(CartItemRequest request);
}
