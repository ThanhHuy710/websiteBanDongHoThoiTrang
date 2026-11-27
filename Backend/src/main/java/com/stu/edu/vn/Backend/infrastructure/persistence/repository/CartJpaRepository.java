package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartJpaRepository extends JpaRepository<CartEntity, String> {

    Optional<CartEntity> findByIdAndDeletedAtIsNull(String id);

    Optional<CartEntity> findByUserIdAndDeletedAtIsNull(String userId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE CartEntity c SET c.deletedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    void softDeleteById(@Param("id") String id);
}
