package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.Cart;
import java.util.Optional;

public interface CartRepository {

    Optional<Cart> findById(String id);

    Optional<Cart> findByUserId(String userId);

    Cart save(Cart cart);

    void softDeleteById(String id);
}
