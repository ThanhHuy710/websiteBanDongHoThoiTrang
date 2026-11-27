package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.model.Blog;
import com.stu.edu.vn.Backend.domain.repository.BlogRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.UUID;
import java.text.Normalizer;
import java.util.regex.Pattern;
import com.stu.edu.vn.Backend.interfaces.dto.blog.BlogRequest;
import com.stu.edu.vn.Backend.domain.model.User;

import java.util.List;

import com.stu.edu.vn.Backend.domain.common.PageResult;

// Quản lý bài viết, slug, tác giả và thao tác xóa mềm.
@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;
    private final UserRepository userRepository;
    private final com.stu.edu.vn.Backend.interfaces.mapper.BlogMapper blogMapper;

    // Lấy danh sách bài viết theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<Blog> getBlogs(int page, int size) {
        return blogRepository.findBlogs(page, size);
    }

    // Tìm bài viết theo tiêu đề và phân trang.
    @Transactional(readOnly = true)
    public PageResult<Blog> searchBlogs(String title, int page, int size) {
        return blogRepository.searchBlogsByTitle(title, page, size);
    }

    // Tra cứu bài viết công khai bằng slug.
    @Transactional(readOnly = true)
    public Blog getBlogBySlug(String slug) {
        return blogRepository.findBySlug(slug).orElse(null);
    }

    // Sinh slug không dấu kèm hậu tố ngẫu nhiên để tránh trùng.
    private String generateSlug(String title) {
        String slug = Normalizer.normalize(title, Normalizer.Form.NFD);
        slug = Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(slug).replaceAll("");
        slug = slug.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return slug + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    // Tạo bài viết và gắn tác giả đang đăng nhập nếu có.
    @Transactional
    public Blog createBlog(BlogRequest request) {
        // Sinh slug duy nhất từ tiêu đề bài viết.
        String slug = generateSlug(request.getTitle());
        // Lấy mã tác giả từ SecurityContext.
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        
        String finalUserId = (userId != null && !"anonymousUser".equals(userId)) ? userId : null;

        User user = null;
        // Gắn tác giả khi request đến từ người dùng đã xác thực.
        if (finalUserId != null) {
            user = userRepository.findById(finalUserId)
                    .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));
        }

        Blog blog = blogMapper.requestToDomain(request);
        blog.setSlug(slug);
        blog.setUser(user);
        blog.setCreatedAt(LocalDateTime.now());
                
        return blogRepository.save(blog);
    }

    // Cập nhật nội dung và sinh lại slug khi tiêu đề thay đổi.
    @Transactional
    public Blog updateBlog(String id, BlogRequest request) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết"));
                
        // Chỉ đổi slug khi tiêu đề bài viết thực sự thay đổi.
        if (!blog.getTitle().equals(request.getTitle())) {
            blog.setSlug(generateSlug(request.getTitle()));
        }
        
        blogMapper.updateDomainFromRequest(request, blog);
        blog.setUpdatedAt(LocalDateTime.now());
        
        return blogRepository.save(blog);
    }

    // Cập nhật ảnh đại diện và trả URL cũ để hỗ trợ dọn tệp.
    @Transactional
    public String updateBlogThumbnailUrl(String id, String thumbnailUrl) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết"));
        String oldUrl = blog.getThumbnail();
        blog.setThumbnail(thumbnailUrl);
        blogRepository.save(blog);
        return oldUrl;
    }

    // Xóa mềm bài viết bằng thời điểm xóa.
    @Transactional
    public void deleteBlog(String id) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết"));
        blog.setDeletedAt(LocalDateTime.now());
        blogRepository.save(blog);
    }
}
