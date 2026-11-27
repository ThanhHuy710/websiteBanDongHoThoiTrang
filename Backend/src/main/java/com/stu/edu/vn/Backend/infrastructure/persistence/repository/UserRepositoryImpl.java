package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BranchEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CustomerRankEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.UserEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserEntityMapper userEntityMapper;
    private final EntityManager entityManager;

    @Override
    public PageResult<User> searchAdvanced(String keyword, List<Boolean> isActives, List<String> roles, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserEntity> entityPage = userJpaRepository.searchAdvanced(keyword, isActives, roles, pageable);

        List<User> data = userEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<User> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserEntity> entityPage = userJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<User> data = userEntityMapper.listEntityToDomain(entityPage.getContent());

        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<User> findById(String id) {
        Optional<UserEntity> optionalEntity = userJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<User> optionalDomain = optionalEntity.map(
                entity -> userEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Optional<User> findByKeycloakUuid(String keycloakUuid) {
        Optional<UserEntity> optionalEntity = userJpaRepository.findByKeycloakUuidAndDeletedAtIsNull(keycloakUuid);
        Optional<User> optionalDomain = optionalEntity.map(
                entity -> userEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        Optional<UserEntity> optionalEntity = userJpaRepository.findByUsernameAndDeletedAtIsNull(username);
        Optional<User> optionalDomain = optionalEntity.map(
                entity -> userEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        Optional<UserEntity> optionalEntity = userJpaRepository.findByEmailAndDeletedAtIsNull(email);
        Optional<User> optionalDomain = optionalEntity.map(
                entity -> userEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsernameAndDeletedAtIsNull(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmailAndDeletedAtIsNull(email);
    }

    @Override
    public boolean existsByUsernameAndIdNot(String username, String id) {
        return userJpaRepository.existsByUsernameAndIdNotAndDeletedAtIsNull(username, id);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, String id) {
        return userJpaRepository.existsByEmailAndIdNotAndDeletedAtIsNull(email, id);
    }

    @Override
    public boolean existsByRankId(String rankId) {
        return userJpaRepository.existsByRank_IdAndDeletedAtIsNull(rankId);
    }

    @Override
    @Transactional
    public User save(User user) {
        UserEntity entity = userEntityMapper.domainToEntity(user);
        if (entity.getBranch() != null && entity.getBranch().getId() != null) {
            entity.setBranch(entityManager.getReference(BranchEntity.class, entity.getBranch().getId()));
        }
        if (entity.getRank() != null && entity.getRank().getId() != null) {
            entity.setRank(entityManager.getReference(CustomerRankEntity.class, entity.getRank().getId()));
        }

        UserEntity savedEntity = userJpaRepository.save(entity);
        return userEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    @Transactional
    public void softDeleteById(String id) {
        userJpaRepository.softDeleteById(id);
    }
}
