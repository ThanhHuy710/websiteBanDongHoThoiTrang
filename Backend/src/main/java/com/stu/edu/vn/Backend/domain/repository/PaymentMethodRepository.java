package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.PaymentMethod;

import java.util.Optional;

public interface PaymentMethodRepository {

    Optional<PaymentMethod> findById(String id);

    boolean existsById(String id);
}
