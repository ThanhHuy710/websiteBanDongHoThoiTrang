package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.Style;
import com.stu.edu.vn.Backend.domain.repository.StyleRepository;
import com.stu.edu.vn.Backend.interfaces.dto.style.CreateStyleRequest;
import com.stu.edu.vn.Backend.interfaces.dto.style.StyleResponse;
import com.stu.edu.vn.Backend.interfaces.dto.style.UpdateStyleRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.StyleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Quản lý danh mục phong cách thiết kế của đồng hồ.
@Service
@RequiredArgsConstructor
public class StyleService {

    private final StyleRepository styleRepository;
    private final StyleMapper styleMapper;

    // Lấy danh sách phong cách theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<StyleResponse> getAllStyles(int page, int size) {
        PageResult<Style> pageResult = styleRepository.findAll(page, size);

        List<StyleResponse> responseList = pageResult.getData()
                .stream()
                .map(styleMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Tìm phong cách theo tên.
    @Transactional(readOnly = true)
    public PageResult<StyleResponse> searchStyles(String name, int page, int size) {
        PageResult<Style> pageResult = styleRepository.search(name, page, size);

        List<StyleResponse> responseList = pageResult.getData()
                .stream()
                .map(styleMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Lấy chi tiết phong cách theo mã.
    @Transactional(readOnly = true)
    public StyleResponse getStyleById(String id) {
        Style style = findStyleOrThrow(id);
        return styleMapper.domainToResponse(style);
    }

    // Tạo phong cách sau khi kiểm tra tên duy nhất.
    @Transactional
    public StyleResponse createStyle(CreateStyleRequest request) {
        Style style = styleMapper.requestToDomain(request);
        style.setId(UUID.randomUUID().toString());

        validateForCreation(style);

        Style savedStyle = styleRepository.save(style);
        return styleMapper.domainToResponse(savedStyle);
    }

    // Cập nhật phong cách hiện có.
    @Transactional
    public StyleResponse updateStyle(String id, UpdateStyleRequest request) {
        Style existingStyle = findStyleOrThrow(id);

        Style updatedStyle = new Style(existingStyle.getId(), existingStyle.getName());
        styleMapper.updateDomainFromRequest(request, updatedStyle);

        validateForUpdate(existingStyle, updatedStyle);

        styleMapper.updateDomainFromRequest(request, existingStyle);
        Style savedStyle = styleRepository.save(existingStyle);
        return styleMapper.domainToResponse(savedStyle);
    }

    // Xóa mềm phong cách theo mã.
    @Transactional
    public void deleteStyle(String id) {
        findStyleOrThrow(id);
        styleRepository.softDeleteById(id);
    }

    // Tìm phong cách hoặc báo lỗi không tồn tại.
    private Style findStyleOrThrow(String id) {
        return styleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.STYLE_NOT_FOUND));
    }

    // Kiểm tra dữ liệu trước khi tạo mới.
    private void validateForCreation(Style entity) {
        checkNameUniqueness(entity.getName());
    }

    // Kiểm tra dữ liệu thay đổi trước khi cập nhật.
    private void validateForUpdate(Style existingEntity, Style updatedEntity) {
        boolean nameChanged = !existingEntity.getName().equalsIgnoreCase(updatedEntity.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedEntity.getName());
        }
    }

    // Bảo đảm tên phong cách không bị trùng.
    private void checkNameUniqueness(String name) {
        if (styleRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.STYLE_NAME_DUPLICATED);
        }
    }
}
