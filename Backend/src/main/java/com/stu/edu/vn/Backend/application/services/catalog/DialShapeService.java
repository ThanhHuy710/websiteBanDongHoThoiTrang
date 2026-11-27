package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.DialShape;
import com.stu.edu.vn.Backend.domain.repository.DialShapeRepository;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.CreateDialShapeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.DialShapeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.UpdateDialShapeRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.DialShapeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Quản lý danh mục hình dáng mặt số của đồng hồ.
@Service
@RequiredArgsConstructor
public class DialShapeService {

    private final DialShapeRepository dialShapeRepository;
    private final DialShapeMapper dialShapeMapper;

    // Lấy danh sách hình dáng mặt số theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<DialShapeResponse> getAllDialShapes(int page, int size) {
        PageResult<DialShape> pageResult = dialShapeRepository.findAll(page, size);

        List<DialShapeResponse> responseList = pageResult.getData()
                .stream()
                .map(dialShapeMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Tìm hình dáng mặt số theo tên.
    @Transactional(readOnly = true)
    public PageResult<DialShapeResponse> searchDialShapes(String name, int page, int size) {
        PageResult<DialShape> pageResult = dialShapeRepository.search(name, page, size);

        List<DialShapeResponse> responseList = pageResult.getData()
                .stream()
                .map(dialShapeMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Lấy chi tiết hình dáng mặt số theo mã.
    @Transactional(readOnly = true)
    public DialShapeResponse getDialShapeById(String id) {
        DialShape dialShape = findDialShapeOrThrow(id);
        return dialShapeMapper.domainToResponse(dialShape);
    }

    // Tạo hình dáng mặt số sau khi kiểm tra tên duy nhất.
    @Transactional
    public DialShapeResponse createDialShape(CreateDialShapeRequest request) {
        DialShape dialShape = dialShapeMapper.requestToDomain(request);
        dialShape.setId(UUID.randomUUID().toString());

        validateForCreation(dialShape);

        DialShape savedDialShape = dialShapeRepository.save(dialShape);
        return dialShapeMapper.domainToResponse(savedDialShape);
    }

    // Cập nhật hình dáng mặt số hiện có.
    @Transactional
    public DialShapeResponse updateDialShape(String id, UpdateDialShapeRequest request) {
        DialShape existingDialShape = findDialShapeOrThrow(id);

        DialShape updatedDialShape = new DialShape(existingDialShape.getId(), existingDialShape.getName());
        dialShapeMapper.updateDomainFromRequest(request, updatedDialShape);

        validateForUpdate(existingDialShape, updatedDialShape);

        dialShapeMapper.updateDomainFromRequest(request, existingDialShape);
        DialShape savedDialShape = dialShapeRepository.save(existingDialShape);
        return dialShapeMapper.domainToResponse(savedDialShape);
    }

    // Xóa mềm hình dáng mặt số theo mã.
    @Transactional
    public void deleteDialShape(String id) {
        findDialShapeOrThrow(id);
        dialShapeRepository.softDeleteById(id);
    }

    // Tìm hình dáng mặt số hoặc báo lỗi không tồn tại.
    private DialShape findDialShapeOrThrow(String id) {
        return dialShapeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIAL_SHAPE_NOT_FOUND));
    }

    // Kiểm tra dữ liệu trước khi tạo mới.
    private void validateForCreation(DialShape entity) {
        checkNameUniqueness(entity.getName());
    }

    // Kiểm tra dữ liệu thay đổi trước khi cập nhật.
    private void validateForUpdate(DialShape existingEntity, DialShape updatedEntity) {
        boolean nameChanged = !existingEntity.getName().equalsIgnoreCase(updatedEntity.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedEntity.getName());
        }
    }

    // Bảo đảm tên hình dáng mặt số không bị trùng.
    private void checkNameUniqueness(String name) {
        if (dialShapeRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.DIAL_SHAPE_NAME_DUPLICATED);
        }
    }
}
