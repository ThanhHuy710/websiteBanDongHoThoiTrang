package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.model.Blog;
import java.util.List;
import java.util.Optional;

import com.stu.edu.vn.Backend.domain.common.PageResult;

public interface BlogRepository {
    PageResult<Blog> findBlogs(int page, int size);
    PageResult<Blog> searchBlogsByTitle(String title, int page, int size);
    Optional<Blog> findBySlug(String slug);
    Optional<Blog> findById(String id);
    Blog save(Blog blog);
}
