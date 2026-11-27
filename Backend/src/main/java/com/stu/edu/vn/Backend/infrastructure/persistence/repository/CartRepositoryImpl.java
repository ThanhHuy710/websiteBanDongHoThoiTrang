package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.Cart;
import com.stu.edu.vn.Backend.domain.model.CartDetail;
import com.stu.edu.vn.Backend.domain.repository.CartRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CartDetailEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CartEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.CartDetailEntityMapper;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.CartEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CartRepositoryImpl implements CartRepository {

    private final CartJpaRepository cartJpaRepository;
    private final CartDetailJpaRepository cartDetailJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final ProductVariantJpaRepository productVariantJpaRepository;

    private final CartEntityMapper cartEntityMapper;
    private final CartDetailEntityMapper cartDetailEntityMapper;

    @Override
    public Optional<Cart> findById(String id) {
        return cartJpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(entity -> {
                    Cart domain = cartEntityMapper.entityToDomain(entity);
                    List<CartDetailEntity> detailEntities = cartDetailJpaRepository.findByCartIdInAndDeletedAtIsNull(List.of(entity.getId()));
                    List<CartDetail> details = new ArrayList<>(detailEntities.stream()
                            .map(cartDetailEntityMapper::entityToDomain)
                            .toList());
                    domain.setDetails(details);
                    return domain;
                });
    }

    @Override
    public Optional<Cart> findByUserId(String userId) {
        return cartJpaRepository.findByUserIdAndDeletedAtIsNull(userId)
                .map(entity -> {
                    Cart domain = cartEntityMapper.entityToDomain(entity);
                    List<CartDetailEntity> detailEntities = cartDetailJpaRepository.findByCartIdInAndDeletedAtIsNull(List.of(entity.getId()));
                    List<CartDetail> details = new ArrayList<>(detailEntities.stream()
                            .map(cartDetailEntityMapper::entityToDomain)
                            .toList());
                    domain.setDetails(details);
                    return domain;
                });
    }

    @Override
    public Cart save(Cart cart) {
        boolean isExisting = cart.getId() != null && cartJpaRepository.existsById(cart.getId());

        CartEntity cartEntity;
        if (isExisting) {
            cartEntity = cartJpaRepository.findById(cart.getId())
                    .orElseThrow(() -> new IllegalStateException("Cart entity not found during update: " + cart.getId()));
            cartEntity.getDetails().clear();
        } else {
            cartEntity = new CartEntity();
            cartEntity.setId(cart.getId());
        }

        cartEntity.setDeletedAt(cart.getDeletedAt());

        if (cart.getUser() != null && cart.getUser().getId() != null) {
            cartEntity.setUser(userJpaRepository.getReferenceById(cart.getUser().getId()));
        }

        if (cart.getDetails() != null && !cart.getDetails().isEmpty()) {
            for (CartDetail detailDomain : cart.getDetails()) {
                CartDetailEntity detailEntity = cartDetailEntityMapper.domainToEntity(detailDomain);
                detailEntity.setCart(cartEntity);
                cartEntity.addDetail(detailEntity);
            }
        }

        CartEntity savedEntity = cartJpaRepository.save(cartEntity);
        Cart savedDomain = cartEntityMapper.entityToDomain(savedEntity);

        List<CartDetail> savedDetails = new ArrayList<>(savedEntity.getDetails().stream()
                .map(cartDetailEntityMapper::entityToDomain)
                .toList());
        savedDomain.setDetails(savedDetails);

        return savedDomain;
    }

    @Override
    public void softDeleteById(String id) {
        cartJpaRepository.softDeleteById(id);
    }
}
