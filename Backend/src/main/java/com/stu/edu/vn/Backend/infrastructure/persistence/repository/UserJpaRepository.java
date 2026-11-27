package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, String> {

    Page<UserEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT u FROM UserEntity u WHERE u.deletedAt IS NULL " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (COALESCE(:isActives, NULL) IS NULL OR u.isActive IN :isActives) " +
           "AND (COALESCE(:roles, NULL) IS NULL OR u.role IN :roles)")
    Page<UserEntity> searchAdvanced(@Param("keyword") String keyword, 
                                    @Param("isActives") java.util.List<Boolean> isActives, 
                                    @Param("roles") java.util.List<String> roles, 
                                    Pageable pageable);


    Optional<UserEntity> findByIdAndDeletedAtIsNull(String id);

    Optional<UserEntity> findByKeycloakUuidAndDeletedAtIsNull(String keycloakUuid);

    Optional<UserEntity> findByUsernameAndDeletedAtIsNull(String username);

    Optional<UserEntity> findByEmailAndDeletedAtIsNull(String email);

    boolean existsByUsernameAndDeletedAtIsNull(String username);

    boolean existsByEmailAndDeletedAtIsNull(String email);

    boolean existsByUsernameAndIdNotAndDeletedAtIsNull(String username, String id);

    boolean existsByEmailAndIdNotAndDeletedAtIsNull(String email, String id);

    boolean existsByRank_IdAndDeletedAtIsNull(String rankId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE UserEntity u SET u.deletedAt = CURRENT_TIMESTAMP WHERE u.id = :id")
    void softDeleteById(@Param("id") String id);
}
