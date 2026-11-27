package com.stu.edu.vn.Backend.infrastructure.integration.cloudinary;

import com.stu.edu.vn.Backend.infrastructure.integration.cloudinary.config.CloudinaryConfig;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryClient {

    private final Cloudinary cloudinary;

    public String uploadFile(MultipartFile file, String folderName) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null) {
                int lastDotIndex = originalFilename.lastIndexOf('.');
                if (lastDotIndex >= 0 && lastDotIndex < originalFilename.length() - 1) {
                    String candidate = originalFilename
                            .substring(lastDotIndex + 1)
                            .toLowerCase(Locale.ROOT);
                    if (candidate.matches("[a-z0-9]{1,10}")) {
                        extension = "jpeg".equals(candidate) ? "jpg" : candidate;
                    }
                }
            }

            String publicId = System.currentTimeMillis()
                    + "_"
                    + UUID.randomUUID().toString().replace("-", "");

            Map<String, Object> uploadOptions = ObjectUtils.asMap(
                    "folder", folderName,
                    "public_id", publicId,
                    "overwrite", false,
                    "unique_filename", false
            );
            if (!extension.isEmpty()) {
                uploadOptions.put("format", extension);
            }

            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    uploadOptions
            );
            return uploadResult.get("secure_url").toString();
        } catch (IOException e) {
            log.error("Lỗi khi upload file lên Cloudinary", e);
            throw new BusinessException(ErrorCode.UNCATEGORIZED_EXCEPTION); 
        }
    }

    public void deleteFileByUrl(String url) {
        if (url == null || url.trim().isEmpty() || !url.contains("cloudinary.com")) {
            return; // Bỏ qua nếu không phải link Cloudinary hoặc rỗng
        }
        try {
            // VD URL: https://res.cloudinary.com/hqiqib7n/image/upload/v1720364912/watch_store/avatars/abcdf.jpg
            // Cần lấy đoạn public_id: watch_store/avatars/abcdf
            String publicId = extractPublicId(url);
            if (publicId != null) {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                log.info("Đã xóa ảnh cũ trên Cloudinary: {}", publicId);
            }
        } catch (Exception e) {
            log.error("Lỗi khi xóa file cũ trên Cloudinary: {}", url, e);
        }
    }

    private String extractPublicId(String url) {
        try {
            // Cắt phần "/upload/"
            int uploadIndex = url.indexOf("/upload/");
            if (uploadIndex == -1) return null;
            
            String path = url.substring(uploadIndex + 8);
            
            // Bỏ qua phần "v123456/" nếu có
            if (path.matches("^v\\d+/.*")) {
                path = path.substring(path.indexOf('/') + 1);
            }
            
            // Cắt bỏ phần mở rộng file (.jpg, .png)
            int dotIndex = path.lastIndexOf('.');
            if (dotIndex != -1) {
                path = path.substring(0, dotIndex);
            }
            return path;
        } catch (Exception e) {
            log.warn("Không thể trích xuất public_id từ URL: {}", url);
            return null;
        }
    }
}
