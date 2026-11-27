package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.BlogService;
import com.stu.edu.vn.Backend.domain.model.Blog;
import com.stu.edu.vn.Backend.infrastructure.integration.sendmail.SendMailClient;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.blog.BlogResponse;
import com.stu.edu.vn.Backend.interfaces.dto.blog.BlogRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.BlogMapper;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import com.stu.edu.vn.Backend.domain.common.PageResult;

@RestController
@RequestMapping("/v1/blogs")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;
    private final BlogMapper blogMapper;

    private final SendMailClient sendMailClient;
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<BlogResponse>>> getAllBlogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageResult<Blog> blogPage = blogService.getBlogs(page, size);
        PageResult<BlogResponse> result = blogMapper.listDomainToResponse(blogPage);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách blog thành công", result));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<BlogResponse>>> searchBlogs(
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageResult<Blog> blogPage = blogService.searchBlogs(title, page, size);
        PageResult<BlogResponse> result = blogMapper.listDomainToResponse(blogPage);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm bài viết thành công", result));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<BlogResponse>> getBlogBySlug(@PathVariable String slug) {
        Blog blog = blogService.getBlogBySlug(slug);
        if (blog == null) {
            return ResponseEntity.ok(ApiResponse.failure(404, "Không tìm thấy bài viết"));
        }
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết blog thành công", blogMapper.domainToResponse(blog)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BlogResponse>> createBlog(@RequestBody BlogRequest request) {
        Blog blog = blogService.createBlog(request);
        return ResponseEntity.ok(ApiResponse.success("Thêm bài viết thành công", blogMapper.domainToResponse(blog)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BlogResponse>> updateBlog(@PathVariable String id, @RequestBody BlogRequest request) {
        Blog blog = blogService.updateBlog(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bài viết thành công", blogMapper.domainToResponse(blog)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBlog(@PathVariable String id) {
        blogService.deleteBlog(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa bài viết thành công", null));
    }
}
