package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.CartDetail;
import java.util.List;
import java.util.Optional;


public interface CartDetailRepository {

    Optional<CartDetail> findById(String id);

    List<CartDetail> findByCartId(String cartId);

    CartDetail save(CartDetail detail);

    List<CartDetail> saveAll(List<CartDetail> details);

    void softDeleteById(String id);
}
