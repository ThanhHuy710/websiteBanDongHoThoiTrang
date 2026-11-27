package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.User;

import java.util.Optional;

public interface UserRepository {

    PageResult<User> searchAdvanced(String keyword, java.util.List<Boolean> isActives, java.util.List<String> roles, int page, int size);
    PageResult<User> findAll(int page, int size);
    Optional<User> findById(String id);
    Optional<User> findByKeycloakUuid(String keycloakUuid);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsernameAndIdNot(String username, String id);
    boolean existsByEmailAndIdNot(String email, String id);
    boolean existsByRankId(String rankId);
    User save(User user);
    void softDeleteById(String id);
}
