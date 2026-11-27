package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CartDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartDetailJpaRepository extends JpaRepository<CartDetailEntity, String> {

    Optional<CartDetailEntity> findByIdAndDeletedAtIsNull(String id);

    List<CartDetailEntity> findByCartIdAndDeletedAtIsNull(String cartId);

    @Query("SELECT d FROM CartDetailEntity d WHERE d.cart.id IN :cartIds AND d.deletedAt IS NULL")
    List<CartDetailEntity> findByCartIdInAndDeletedAtIsNull(@Param("cartIds") List<String> cartIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE CartDetailEntity cd SET cd.deletedAt = CURRENT_TIMESTAMP WHERE cd.id = :id")
    void softDeleteById(@Param("id") String id);
}
