package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CustomerRankEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRankJpaRepository extends JpaRepository<CustomerRankEntity, String> {

    Page<CustomerRankEntity> findAllByDeletedAtIsNull(Pageable pageable);

    List<CustomerRankEntity> findAllByDeletedAtIsNullOrderByMinSpendDesc();

    Optional<CustomerRankEntity> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    boolean existsByMinSpendAndDeletedAtIsNull(java.math.BigDecimal minSpend);

    boolean existsByNameAndIdNotAndDeletedAtIsNull(String name, String id);

    boolean existsByMinSpendAndIdNotAndDeletedAtIsNull(java.math.BigDecimal minSpend, String id);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE CustomerRankEntity r SET r.deletedAt = CURRENT_TIMESTAMP WHERE r.id = :id")
    void softDeleteById(@Param("id") String id);
}
