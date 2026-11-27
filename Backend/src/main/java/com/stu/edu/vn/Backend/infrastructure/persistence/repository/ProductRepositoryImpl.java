package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import java.math.BigDecimal;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.ProductEntityMapper;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.ProductVariantEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductRepositoryImpl implements ProductRepository {


    private final ProductJpaRepository productJpaRepository;

    private final ProductEntityMapper productEntityMapper;
    private final EntityManager entityManager;


    @Override
    public PageResult<Product> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductEntity> entityPage = productJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<Product> products = productEntityMapper.listEntityToDomain(entityPage.getContent());
        return new PageResult<>(
                products,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public Optional<Product> findById(String id) {
        Optional<ProductEntity> optionalEntity = productJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Product> optionalDomain = optionalEntity.map(
                entity -> productEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByName(String name) {

        return productJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public List<Product> findTopSellingWatches(String watchTypeId, int limit) {
        List<String> orderedIds = productJpaRepository.findTopSellingWatchIds(
                watchTypeId,
                PageRequest.of(0, limit)
        );
        if (orderedIds.isEmpty()) {
            return List.of();
        }

        Map<String, ProductEntity> entitiesById = new HashMap<>();
        productJpaRepository.findAllActiveByIdInWithDetails(orderedIds)
                .forEach(entity -> entitiesById.put(entity.getId(), entity));

        return orderedIds.stream()
                .map(entitiesById::get)
                .filter(Objects::nonNull)
                .map(productEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public boolean existsByCategoryId(String categoryId) {
        return productJpaRepository.existsByCategory_IdAndDeletedAtIsNull(categoryId);
    }

    @Override
    @Transactional
    public Product save(Product product) {
        ProductEntity entity = productEntityMapper.domainToEntity(product);
        if (entity.getCategory() != null && entity.getCategory().getId() != null) {
            entity.setCategory(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.CategoryEntity.class,
                    entity.getCategory().getId()));
        }
        if (entity.getBrand() != null && entity.getBrand().getId() != null) {
            entity.setBrand(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.BrandEntity.class,
                    entity.getBrand().getId()));
        }
        if (entity.getWatchType() != null && entity.getWatchType().getId() != null) {
            entity.setWatchType(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.WatchTypeEntity.class,
                    entity.getWatchType().getId()));
        }
        if (entity.getMovementType() != null && entity.getMovementType().getId() != null) {
            entity.setMovementType(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.MovementTypeEntity.class,
                    entity.getMovementType().getId()));
        }
        if (entity.getDialShape() != null && entity.getDialShape().getId() != null) {
            entity.setDialShape(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.DialShapeEntity.class,
                    entity.getDialShape().getId()));
        }
        if (entity.getStyle() != null && entity.getStyle().getId() != null) {
            entity.setStyle(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.StyleEntity.class,
                    entity.getStyle().getId()));
        }
        if (entity.getGlassMaterial() != null && entity.getGlassMaterial().getId() != null) {
            entity.setGlassMaterial(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.GlassMaterialEntity.class,
                    entity.getGlassMaterial().getId()));
        }

        // MapStruct không tự động gán tham chiếu ngược từ Con về Cha (OneToMany)
        // Nên phải lặp qua từng Variant để gán Parent thủ công, giúp JPA lưu được khóa ngoại product_id
        if (entity.getVariants() != null) {
            for (ProductVariantEntity variant : entity.getVariants()) {
                variant.setProduct(entity);
                if (variant.getStrapMaterial() != null && variant.getStrapMaterial().getId() != null) {
                    variant.setStrapMaterial(entityManager.getReference(
                            com.stu.edu.vn.Backend.infrastructure.persistence.entity.StrapMaterialEntity.class,
                            variant.getStrapMaterial().getId()));
                }
            }
        }

        ProductEntity savedEntity = productJpaRepository.save(entity);
        return productEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    @Transactional
    public void softDeleteById(String id) {
        productJpaRepository.softDeleteById(id);
    }

    @Override
    public PageResult<Product> searchAdvanced(String keyword, List<String> categoryIds, List<String> brandIds, List<String> watchTypeIds, List<String> movementTypeIds, List<String> styleIds, List<String> glassMaterialIds, List<String> dialShapeIds, String strapMaterialId, BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        
        Page<ProductEntity> entityPage = productJpaRepository.searchAdvanced(keyword, categoryIds, brandIds, watchTypeIds, movementTypeIds, styleIds, glassMaterialIds, dialShapeIds, strapMaterialId, minPrice, maxPrice, pageable);
        List<Product> products = productEntityMapper.listEntityToDomain(entityPage.getContent());
        return new PageResult<>(
                products,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

}
