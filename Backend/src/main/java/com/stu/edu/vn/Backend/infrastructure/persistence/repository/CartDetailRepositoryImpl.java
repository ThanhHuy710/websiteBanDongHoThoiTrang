package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.CartDetail;
import com.stu.edu.vn.Backend.domain.repository.CartDetailRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CartDetailEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.CartDetailEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CartDetailRepositoryImpl implements CartDetailRepository {

    private final CartDetailJpaRepository cartDetailJpaRepository;
    private final CartJpaRepository cartJpaRepository;
    private final ProductVariantJpaRepository productVariantJpaRepository;
    private final CartDetailEntityMapper cartDetailEntityMapper;

    @Override
    public Optional<CartDetail> findById(String id) {
        Optional<CartDetailEntity> optionalEntity = cartDetailJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<CartDetail> optionalDomain = optionalEntity.map(entity -> cartDetailEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public List<CartDetail> findByCartId(String cartId) {
        return cartDetailJpaRepository.findByCartIdAndDeletedAtIsNull(cartId).stream()
                .map(cartDetailEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public CartDetail save(CartDetail detail) {
        CartDetailEntity entity = cartDetailEntityMapper.domainToEntity(detail);
        
        CartDetailEntity savedEntity = cartDetailJpaRepository.save(entity);
        return cartDetailEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public List<CartDetail> saveAll(List<CartDetail> details) {
        List<CartDetailEntity> entities = details.stream()
                .map(detail -> {
                    CartDetailEntity entity = cartDetailEntityMapper.domainToEntity(detail);
                    return entity;
                })
                .toList();
        List<CartDetailEntity> savedEntities = cartDetailJpaRepository.saveAll(entities);
        return savedEntities.stream()
                .map(cartDetailEntityMapper::entityToDomain)
                .toList();
    }

    @Override
    public void softDeleteById(String id) {
        cartDetailJpaRepository.softDeleteById(id);
    }
}
