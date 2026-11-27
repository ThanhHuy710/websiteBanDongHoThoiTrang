package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.ReviewService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Review;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.review.ReviewRequest;
import com.stu.edu.vn.Backend.interfaces.dto.review.ReviewResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.ReviewMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<PageResult<ReviewResponse>>> getReviewsByProductId(
            @PathVariable String productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
            
        PageResult<Review> result = reviewService.getReviewsByProductId(productId, page, size);
        PageResult<ReviewResponse> pageResult = reviewMapper.listDomainToResponse(result);
                
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đánh giá thành công", pageResult));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody ReviewRequest request) {
        Review review = reviewService.createReview(userId, request);
        ReviewResponse response = reviewMapper.domainToResponse(review);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đánh giá sản phẩm thành công", response));
    }

    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<PageResult<ReviewResponse>>> getAllReviewsAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
            
        PageResult<Review> result = reviewService.getAllReviewsAdmin(page, size);
        PageResult<ReviewResponse> pageResult = reviewMapper.listDomainToResponse(result);
                
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đánh giá thành công", pageResult));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<ReviewResponse>>> advancedSearch(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
            
        PageResult<Review> result = reviewService.advancedSearch(keyword, rating, sortDirection, page, size);
        PageResult<ReviewResponse> pageResult = reviewMapper.listDomainToResponse(result);
                
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm đánh giá thành công", pageResult));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable String id,
            @Valid @RequestBody ReviewRequest request) {
        Review review = reviewService.updateReview(userId, id, request);
        ReviewResponse response = reviewMapper.domainToResponse(review);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật đánh giá thành công", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable String id) {
        reviewService.deleteReview(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa đánh giá thành công"));
    }
}
