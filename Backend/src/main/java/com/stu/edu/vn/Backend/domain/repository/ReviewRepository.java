package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Review;

import java.util.Optional;

public interface ReviewRepository {
    PageResult<Review> findReviewsByProductId(String productId, int page, int size);
    PageResult<Review> findAllAdmin(int page, int size);
    PageResult<Review> advancedSearch(String keyword, Integer rating, String sortDirection, int page, int size);
    Optional<Review> findById(String id);
    Review save(Review review);
}
