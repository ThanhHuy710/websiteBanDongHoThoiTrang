package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ElectronicWarrantyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ElectronicWarrantyJpaRepository extends JpaRepository<ElectronicWarrantyEntity, String> {

    @Query("SELECT w FROM ElectronicWarrantyEntity w " +
           "WHERE w.deletedAt IS NULL " +
           "AND (:search IS NULL OR w.buyerUser.fullName LIKE %:search% OR w.serial.serialNumber LIKE %:search%)")
    Page<ElectronicWarrantyEntity> findAllBySearchAndDeletedAtIsNull(@Param("search") String search, Pageable pageable);

    @Modifying
    @Query("UPDATE ElectronicWarrantyEntity w SET w.deletedAt = CURRENT_TIMESTAMP WHERE w.id = :id")
    void softDeleteById(@Param("id") String id);

    @Query("SELECT w FROM ElectronicWarrantyEntity w " +
           "JOIN w.serial s " +
           "JOIN s.variant v " +
           "JOIN v.product p " +
           "WHERE w.deletedAt IS NULL " +
           "AND w.buyerUser.id = :userId " +
           "AND (:search IS NULL OR p.name LIKE %:search% OR s.serialNumber LIKE %:search%)")
    Page<ElectronicWarrantyEntity> findByBuyerUserIdAndSearch(@Param("userId") String userId, @Param("search") String search, Pageable pageable);

    boolean existsBySerial_IdAndDeletedAtIsNull(String serialId);
    Optional<ElectronicWarrantyEntity> findByIdAndDeletedAtIsNull(String id);
}
