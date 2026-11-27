package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ReviewEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewJpaRepository extends JpaRepository<ReviewEntity, String> {

    @Query("SELECT r FROM ReviewEntity r WHERE r.variant.product.id = :productId")
    Page<ReviewEntity> findByProductIdAndDeletedAtIsNull(@Param("productId") String productId, Pageable pageable);

    @Query("SELECT r FROM ReviewEntity r WHERE LOWER(r.commentContent) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(r.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(r.variant.product.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<ReviewEntity> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT r FROM ReviewEntity r LEFT JOIN r.user u LEFT JOIN r.variant v LEFT JOIN v.product p " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:rating IS NULL OR r.ratingStars = :rating)")
    Page<ReviewEntity> searchReviewsAdvanced(@Param("keyword") String keyword, @Param("rating") Integer rating, Pageable pageable);
    Optional<ReviewEntity> findByIdAndDeletedAtIsNull(String id);
}
