package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.StrapMaterialEntity;

import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.ProductVariantEntityMapper;
import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductVariantRepositoryImpl implements ProductVariantRepository {

    private final ProductVariantJpaRepository productVariantJpaRepository;
    private final ProductVariantEntityMapper productVariantEntityMapper;
    private final EntityManager entityManager;

    @Override
    public List<ProductVariant> findAllByProductId(String productId) {
        return productVariantEntityMapper.listEntityToDomain(
                productVariantJpaRepository.findAllByProductIdAndDeletedAtIsNull(productId)
        );
    }

    @Override
    public Optional<ProductVariant> findBySku(String sku) {
        Optional<ProductVariantEntity> optionalEntity = productVariantJpaRepository.findBySkuAndDeletedAtIsNull(sku);
        Optional<ProductVariant> optionalDomain = optionalEntity.map(
                entity -> productVariantEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Optional<ProductVariant> findById(String id) {
        Optional<ProductVariantEntity> optionalEntity = productVariantJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<ProductVariant> optionalDomain = optionalEntity.map(
                entity -> productVariantEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public List<ProductVariant> findAllByIdsWithLock(List<String> ids) {
        return productVariantEntityMapper.listEntityToDomain(
                productVariantJpaRepository.findAllByIdsWithLock(ids)
        );
    }



    @Override
    public boolean existsBySku(String sku) {
        return productVariantJpaRepository.existsBySkuAndDeletedAtIsNull(sku);
    }

    @Override
    public boolean existsBySkuAndIdNot(String sku, String id) {
        return productVariantJpaRepository.existsBySkuAndIdNotAndDeletedAtIsNull(sku, id);
    }

    @Override
    @Transactional
    public ProductVariant save(ProductVariant variant) {
        ProductVariantEntity entity = productVariantEntityMapper.domainToEntity(variant);
        if (entity.getProduct() != null && entity.getProduct().getId() != null) {
            entity.setProduct(entityManager.getReference(ProductEntity.class, entity.getProduct().getId()));
        }
        if (entity.getStrapMaterial() != null && entity.getStrapMaterial().getId() != null) {
            entity.setStrapMaterial(entityManager.getReference(
                    StrapMaterialEntity.class, entity.getStrapMaterial().getId()));
        }
        ProductVariantEntity savedEntity = productVariantJpaRepository.save(entity);
        return productVariantEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    @Transactional
    public void softDeleteById(String id) {
        productVariantJpaRepository.softDeleteById(id);
    }

    @Override
    @Transactional
    public void softDeleteAllByProductId(String productId) {
        // Dùng @Query JPQL đã cập nhật: "pv.product.id = :productId"
        productVariantJpaRepository.softDeleteAllByProductId(productId);
    }
}
