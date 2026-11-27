package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.Review;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.ReviewRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.interfaces.dto.review.ReviewRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

// Quản lý đánh giá sản phẩm và kiểm duyệt nội dung bằng AI.
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;
    private final AiModerationService aiModerationService;

    // Tạo đánh giá sau khi xác minh người dùng, biến thể và nội dung.
    @Transactional
    public Review createReview(String userId, ReviewRequest request) {


        ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));

        // Gắn người dùng và biến thể vào đánh giá mới.
        Review review = reviewMapper.requestToDomain(request);
        review.setUser(user);
        review.setVariant(variant);
        review.setCreatedAt(LocalDateTime.now());

        // Kiểm tra quy tắc đánh giá và nội dung trước khi lưu.
        review.validateForCreate();
        validateCommentContent(review.getCommentContent());

        return reviewRepository.save(review);
    }

    // Lấy đánh giá của một sản phẩm theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<Review> getReviewsByProductId(String productId, int page, int size) {
        return reviewRepository.findReviewsByProductId(productId, page, size);
    }

    // Lấy toàn bộ đánh giá cho màn hình quản trị.
    @Transactional(readOnly = true)
    public PageResult<Review> getAllReviewsAdmin(int page, int size) {
        return reviewRepository.findAllAdmin(page, size);
    }

    // Tìm đánh giá theo từ khóa, số sao và chiều sắp xếp.
    @Transactional(readOnly = true)
    public PageResult<Review> advancedSearch(String keyword, Integer rating, String sortDirection, int page, int size) {
        return reviewRepository.advancedSearch(keyword, rating, sortDirection, page, size);
    }

    // Cập nhật đánh giá khi người thao tác là chủ sở hữu.
    @Transactional
    public Review updateReview(String userId, String reviewId, ReviewRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.VALIDATION_ERROR, "Không tìm thấy đánh giá."));

        // Chỉ chủ sở hữu mới được chỉnh sửa đánh giá.
        if (review.getUser() == null || !userId.equals(review.getUser().getId())) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Bạn không có quyền sửa đánh giá này"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));

        ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));

        reviewMapper.updateDomainFromRequest(request, review);
        review.setVariant(variant);
        review.setUser(user);

        // Kiểm tra lại quy tắc và nội dung sau khi cập nhật.
        review.validateForUpdate();
        validateCommentContent(review.getCommentContent());
        
        return reviewRepository.save(review);
    }

    // Xóa mềm đánh giá theo mã.
    @Transactional
    public void deleteReview(String id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.VALIDATION_ERROR, "Không tìm thấy đánh giá."));
        review.setDeletedAt(LocalDateTime.now());
        reviewRepository.save(review);
    }

    // Từ chối nội dung bị mô hình kiểm duyệt đánh dấu không phù hợp.
    private void validateCommentContent(String content) {
        if (content != null
                && !content.isBlank()
                && aiModerationService.isCommentToxic(content)) {
            throw new BusinessException(
                    ErrorCode.INAPPROPRIATE_COMMENT,
                    "Bình luận chứa từ ngữ không phù hợp"
            );
        }
    }
}
