package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.model.Blog;
import com.stu.edu.vn.Backend.domain.repository.BlogRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BlogEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.BlogEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.stu.edu.vn.Backend.domain.common.PageResult;

@Repository
@RequiredArgsConstructor
public class BlogRepositoryImpl implements BlogRepository {

    private final BlogJpaRepository blogJpaRepository;
    private final BlogEntityMapper blogEntityMapper;

    @Override
    public PageResult<Blog> findBlogs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<BlogEntity> entityPage = blogJpaRepository.findAllByDeletedAtIsNull(pageable);

        List<Blog> data = blogEntityMapper.listEntityToDomain(entityPage.getContent());
                
        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public PageResult<Blog> searchBlogsByTitle(String title, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<BlogEntity> entityPage = blogJpaRepository.findAllByTitleContainingIgnoreCaseAndDeletedAtIsNull(title != null ? title.trim() : "", pageable);
        
        List<Blog> data = blogEntityMapper.listEntityToDomain(entityPage.getContent());
                
        return new PageResult<>(data,
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    @Override
    public Optional<Blog> findBySlug(String slug) {
        Optional<BlogEntity> optionalEntity = blogJpaRepository.findBySlugAndDeletedAtIsNull(slug);
        Optional<Blog> optionalBlog = optionalEntity
                .map(entity -> blogEntityMapper.entityToDomain(entity));
        return optionalBlog;
    }

    @Override
    public Optional<Blog> findById(String id) {
        Optional<BlogEntity> optionalEntity = blogJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Blog> optionalBlog = optionalEntity
                .map(entity -> blogEntityMapper.entityToDomain(entity));
        return optionalBlog;
    }

    @Override
    public Blog save(Blog blog) {
        BlogEntity entity = blogEntityMapper.domainToEntity(blog);
        BlogEntity saved = blogJpaRepository.save(entity);
        return blogEntityMapper.entityToDomain(saved);
    }
}
