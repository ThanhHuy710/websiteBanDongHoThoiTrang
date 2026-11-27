package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.BlogService;

import com.stu.edu.vn.Backend.infrastructure.integration.cloudinary.CloudinaryClient;
import com.stu.edu.vn.Backend.application.services.catalog.ProductService;
import com.stu.edu.vn.Backend.application.services.auth.UserService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Uploads", description = "Upload file ảnh lên Cloudinary và lưu CSDL")
@RestController
@RequestMapping("/v1/uploads")
@RequiredArgsConstructor
public class FileUploadController {

    private final CloudinaryClient cloudinaryService;
    private final UserService userService;
    private final ProductService productService;
    private final BlogService blogService;

    @Operation(summary = "Upload một file ảnh chung", description = "Tải file lên hệ thống lưu trữ Cloudinary, trả về URL an toàn.")
    @PostMapping
    public ResponseEntity<ApiResponse<String>> uploadFile(
            @Parameter(description = "File ảnh cần upload", required = true) 
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "Tên thư mục trên Cloudinary (vd: avatars, products)", required = false) 
            @RequestParam(value = "folder", defaultValue = "general") String folder) {
        
        String fileUrl = cloudinaryService.uploadFile(file, folder);
        return ResponseEntity.ok(ApiResponse.success("Tải ảnh lên thành công", fileUrl));
    }

    @Operation(summary = "Upload ảnh đại diện User", description = "Upload ảnh lên Cloudinary và lưu URL vào User. Ảnh cũ sẽ tự động bị xóa.")
    @PostMapping("/user-img/{userId}")
    public ResponseEntity<ApiResponse<String>> uploadUserImage(
            @PathVariable("userId") String userId,
            @Parameter(description = "File ảnh cần upload", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileUrl = cloudinaryService.uploadFile(file, "watch_store/avatars");
        String oldUrl = userService.updateAvatarUrl(userId, fileUrl);
        cloudinaryService.deleteFileByUrl(oldUrl);
        
        return ResponseEntity.ok(ApiResponse.success("Cập nhật ảnh đại diện thành công", fileUrl));
    }

    @Operation(summary = "Upload ảnh Product Variant", description = "Upload ảnh lên Cloudinary và lưu URL vào ProductVariant. Ảnh cũ sẽ tự động bị xóa.")
    @PostMapping("/product-img/{variantId}")
    public ResponseEntity<ApiResponse<String>> uploadProductImage(
            @PathVariable("variantId") String variantId,
            @Parameter(description = "File ảnh cần upload", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileUrl = cloudinaryService.uploadFile(file, "watch_store/products");
        String oldUrl = productService.updateVariantImageUrl(variantId, fileUrl);
        cloudinaryService.deleteFileByUrl(oldUrl);
        
        return ResponseEntity.ok(ApiResponse.success("Cập nhật ảnh sản phẩm thành công", fileUrl));
    }

    @Operation(summary = "Upload ảnh Bài báo (Blog)", description = "Upload ảnh lên Cloudinary và lưu URL vào Blog. Ảnh cũ sẽ tự động bị xóa.")
    @PostMapping("/article-img/{articleId}")
    public ResponseEntity<ApiResponse<String>> uploadArticleImage(
            @PathVariable("articleId") String articleId,
            @Parameter(description = "File ảnh cần upload", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileUrl = cloudinaryService.uploadFile(file, "watch_store/articles");
        String oldUrl = blogService.updateBlogThumbnailUrl(articleId, fileUrl);
        cloudinaryService.deleteFileByUrl(oldUrl);
        
        return ResponseEntity.ok(ApiResponse.success("Cập nhật ảnh bài viết thành công", fileUrl));
    }
}
