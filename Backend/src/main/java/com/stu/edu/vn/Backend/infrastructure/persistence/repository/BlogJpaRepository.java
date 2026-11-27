package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BlogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface BlogJpaRepository extends JpaRepository<BlogEntity, String> {
    List<BlogEntity> findAllByDeletedAtIsNull();
    Optional<BlogEntity> findBySlugAndDeletedAtIsNull(String slug);
    Page<BlogEntity> findAllByDeletedAtIsNull(Pageable pageable);
    Page<BlogEntity> findAllByTitleContainingIgnoreCaseAndDeletedAtIsNull(String title, Pageable pageable);
    Optional<BlogEntity> findByIdAndDeletedAtIsNull(String id);
}
