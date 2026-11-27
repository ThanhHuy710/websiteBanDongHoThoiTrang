package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Category;
import com.stu.edu.vn.Backend.domain.repository.CategoryRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.CategoryEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.CategoryEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepository {

    private final CategoryJpaRepository categoryJpaRepository;
    private final CategoryEntityMapper categoryEntityMapper;
    private final EntityManager entityManager;

    @Override
    public PageResult<Category> findAll(int page, int size) {
        Page<CategoryEntity> entityPage =
                categoryJpaRepository.findAllByDeletedAtIsNull(PageRequest.of(page, size));
        return new PageResult<>(
                categoryEntityMapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public Optional<Category> findById(String id) {
        return categoryJpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(categoryEntityMapper::entityToDomain);
    }

    @Override
    public boolean existsByName(String name) {
        return categoryJpaRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, String id) {
        return categoryJpaRepository.existsByNameAndIdNotAndDeletedAtIsNull(name, id);
    }

    @Override
    public boolean existsByParentId(String parentId) {
        return categoryJpaRepository.existsByParent_IdAndDeletedAtIsNull(parentId);
    }

    @Override
    public Category save(Category category) {
        CategoryEntity entity = categoryEntityMapper.domainToEntity(category);
        if (category.getParentId() != null && !category.getParentId().isBlank()) {
            entity.setParent(entityManager.getReference(CategoryEntity.class, category.getParentId()));
        } else {
            entity.setParent(null);
        }
        return categoryEntityMapper.entityToDomain(categoryJpaRepository.save(entity));
    }

    @Override
    public void softDeleteById(String id) {
        categoryJpaRepository.softDeleteById(id);
    }
}
