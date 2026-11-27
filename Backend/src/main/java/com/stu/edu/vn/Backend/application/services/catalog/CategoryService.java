package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Category;
import com.stu.edu.vn.Backend.domain.repository.CategoryRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;
import com.stu.edu.vn.Backend.interfaces.dto.category.CategoryResponse;
import com.stu.edu.vn.Backend.interfaces.dto.category.CreateCategoryRequest;
import com.stu.edu.vn.Backend.interfaces.dto.category.UpdateCategoryRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

// Quản lý cây danh mục và ngăn quan hệ cha con không hợp lệ.
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    // Lấy danh sách danh mục theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<CategoryResponse> getAll(int page, int size) {
        validatePagination(page, size);
        PageResult<Category> result = categoryRepository.findAll(page, size);
        return new PageResult<>(
                result.getData().stream().map(categoryMapper::domainToResponse).toList(),
                result.getCurrentPage(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    // Lấy chi tiết danh mục theo mã.
    @Transactional(readOnly = true)
    public CategoryResponse getById(String id) {
        return categoryMapper.domainToResponse(findOrThrow(id));
    }

    // Tạo danh mục sau khi kiểm tra tên và danh mục cha.
    @Transactional
    public CategoryResponse create(CreateCategoryRequest request) {
        String normalizedName = request.getName().trim();
        // Tên danh mục phải duy nhất trong hệ thống.
        if (categoryRepository.existsByName(normalizedName)) {
            throw new BusinessException(ErrorCode.CATEGORY_NAME_DUPLICATED);
        }

        validateParent(null, request.getParentId());

        Category category = categoryMapper.requestToDomain(request);
        category.setName(normalizedName);
        category.setParentId(normalizeNullableId(request.getParentId()));
        category.validate();

        return categoryMapper.domainToResponse(categoryRepository.save(category));
    }

    // Cập nhật danh mục mà không tạo vòng lặp trong cây.
    @Transactional
    public CategoryResponse update(String id, UpdateCategoryRequest request) {
        Category category = findOrThrow(id);
        String normalizedName = request.getName().trim();
        // Không cho trùng tên với danh mục khác.
        if (categoryRepository.existsByNameAndIdNot(normalizedName, id)) {
            throw new BusinessException(ErrorCode.CATEGORY_NAME_DUPLICATED);
        }

        validateParent(id, request.getParentId());
        categoryMapper.updateDomainFromRequest(request, category);
        category.setName(normalizedName);
        category.setParentId(normalizeNullableId(request.getParentId()));
        category.validate();

        return categoryMapper.domainToResponse(categoryRepository.save(category));
    }

    // Xóa mềm danh mục chưa được danh mục con hoặc sản phẩm sử dụng.
    @Transactional
    public void delete(String id) {
        findOrThrow(id);
        // Giữ toàn vẹn dữ liệu khi danh mục vẫn đang được tham chiếu.
        if (categoryRepository.existsByParentId(id) || productRepository.existsByCategoryId(id)) {
            throw new BusinessException(
                    ErrorCode.CATEGORY_IN_USE,
                    "Không thể xóa danh mục đang có danh mục con hoặc sản phẩm đang sử dụng."
            );
        }
        categoryRepository.softDeleteById(id);
    }

    // Kiểm tra danh mục cha tồn tại và không tạo chu trình.
    private void validateParent(String categoryId, String rawParentId) {
        String parentId = normalizeNullableId(rawParentId);
        if (parentId == null) {
            return;
        }
        if (parentId.equals(categoryId)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Danh mục không thể là cha của chính nó.");
        }

        Set<String> visited = new HashSet<>();
        String currentId = parentId;
        // Đi ngược chuỗi cha để phát hiện quan hệ vòng.
        while (currentId != null) {
            if (!visited.add(currentId) || currentId.equals(categoryId)) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Quan hệ danh mục cha tạo thành vòng lặp.");
            }
            Category current = categoryRepository.findById(currentId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
            currentId = normalizeNullableId(current.getParentId());
        }
    }

    // Tìm danh mục hoạt động hoặc báo lỗi không tồn tại.
    private Category findOrThrow(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    // Chuẩn hóa ID rỗng thành null trước khi lưu quan hệ.
    private String normalizeNullableId(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    // Giới hạn tham số phân trang trong phạm vi API cho phép.
    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phân trang không hợp lệ.");
        }
    }
}
