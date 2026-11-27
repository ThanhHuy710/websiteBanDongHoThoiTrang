package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Review;
import com.stu.edu.vn.Backend.domain.repository.ReviewRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ReviewEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.ReviewEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ReviewRepositoryImpl implements ReviewRepository {

    private final ReviewJpaRepository reviewJpaRepository;
    private final ReviewEntityMapper reviewEntityMapper;
    private final EntityManager entityManager;

    @Override
    public PageResult<Review> findReviewsByProductId(String productId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ReviewEntity> entityPage = reviewJpaRepository.findByProductIdAndDeletedAtIsNull(productId, pageable);
        
        List<Review> data = reviewEntityMapper.listEntityToDomain(entityPage.getContent());
                
        return new PageResult<>(data, entityPage.getNumber(), entityPage.getTotalPages(), entityPage.getTotalElements());
    }

    @Override
    public PageResult<Review> findAllAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ReviewEntity> entityPage = reviewJpaRepository.findAll(pageable);
        
        List<Review> data = reviewEntityMapper.listEntityToDomain(entityPage.getContent());
                
        return new PageResult<>(data, entityPage.getNumber(), entityPage.getTotalPages(), entityPage.getTotalElements());
    }

    @Override
    public PageResult<Review> advancedSearch(String keyword, Integer rating, String sortDirection, int page, int size) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "createdAt"));
        Page<ReviewEntity> entityPage = reviewJpaRepository.searchReviewsAdvanced(keyword, rating, pageable);
        
        List<Review> data = reviewEntityMapper.listEntityToDomain(entityPage.getContent());
                
        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<Review> findById(String id) {
        Optional<ReviewEntity> optionalEntity = reviewJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Review> optionalDomain = optionalEntity.map(entity -> reviewEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Review save(Review review) {
        ReviewEntity entity = reviewEntityMapper.domainToEntity(review);
        if (entity.getUser() != null && entity.getUser().getId() != null) {
            entity.setUser(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity.class,
                    entity.getUser().getId()));
        }
        if (entity.getVariant() != null && entity.getVariant().getId() != null) {
            entity.setVariant(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity.class,
                    entity.getVariant().getId()));
        }
        ReviewEntity saved = reviewJpaRepository.save(entity);
        return reviewEntityMapper.entityToDomain(saved);
    }
}
