package com.stu.edu.vn.Backend.interfaces.dto.cart;

import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CartResponse {

    private String id;
    private UserResponse user;
    private List<CartDetailResponse> details;
}
