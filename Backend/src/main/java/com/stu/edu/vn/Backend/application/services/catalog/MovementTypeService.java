package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.MovementType;
import com.stu.edu.vn.Backend.domain.repository.MovementTypeRepository;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.CreateMovementTypeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.MovementTypeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.UpdateMovementTypeRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.MovementTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Quản lý danh mục loại máy của đồng hồ.
@Service
@RequiredArgsConstructor
public class MovementTypeService {

    private final MovementTypeRepository movementTypeRepository;
    private final MovementTypeMapper movementTypeMapper;

    // Lấy danh sách loại máy theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<MovementTypeResponse> getAllMovementTypes(int page, int size) {
        PageResult<MovementType> pageResult = movementTypeRepository.findAll(page, size);

        List<MovementTypeResponse> responseList = pageResult.getData()
                .stream()
                .map(movementTypeMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Tìm loại máy theo tên.
    @Transactional(readOnly = true)
    public PageResult<MovementTypeResponse> searchMovementTypes(String name, int page, int size) {
        PageResult<MovementType> pageResult = movementTypeRepository.search(name, page, size);

        List<MovementTypeResponse> responseList = pageResult.getData()
                .stream()
                .map(movementTypeMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Lấy chi tiết loại máy theo mã.
    @Transactional(readOnly = true)
    public MovementTypeResponse getMovementTypeById(String id) {
        MovementType movementType = findMovementTypeOrThrow(id);
        return movementTypeMapper.domainToResponse(movementType);
    }

    // Tạo loại máy sau khi kiểm tra tên duy nhất.
    @Transactional
    public MovementTypeResponse createMovementType(CreateMovementTypeRequest request) {
        MovementType movementType = movementTypeMapper.requestToDomain(request);
        movementType.setId(UUID.randomUUID().toString());

        validateForCreation(movementType);

        MovementType savedMovementType = movementTypeRepository.save(movementType);
        return movementTypeMapper.domainToResponse(savedMovementType);
    }

    // Cập nhật loại máy hiện có.
    @Transactional
    public MovementTypeResponse updateMovementType(String id, UpdateMovementTypeRequest request) {
        MovementType existingMovementType = findMovementTypeOrThrow(id);

        MovementType updatedMovementType = new MovementType(existingMovementType.getId(), existingMovementType.getName());
        movementTypeMapper.updateDomainFromRequest(request, updatedMovementType);

        validateForUpdate(existingMovementType, updatedMovementType);

        movementTypeMapper.updateDomainFromRequest(request, existingMovementType);
        MovementType savedMovementType = movementTypeRepository.save(existingMovementType);
        return movementTypeMapper.domainToResponse(savedMovementType);
    }

    // Xóa mềm loại máy theo mã.
    @Transactional
    public void deleteMovementType(String id) {
        findMovementTypeOrThrow(id);
        movementTypeRepository.softDeleteById(id);
    }

    // Tìm loại máy hoặc báo lỗi không tồn tại.
    private MovementType findMovementTypeOrThrow(String id) {
        return movementTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MOVEMENT_TYPE_NOT_FOUND));
    }

    // Kiểm tra dữ liệu trước khi tạo mới.
    private void validateForCreation(MovementType entity) {
        checkNameUniqueness(entity.getName());
    }

    // Kiểm tra dữ liệu thay đổi trước khi cập nhật.
    private void validateForUpdate(MovementType existingEntity, MovementType updatedEntity) {
        boolean nameChanged = !existingEntity.getName().equalsIgnoreCase(updatedEntity.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedEntity.getName());
        }
    }

    // Bảo đảm tên loại máy không bị trùng.
    private void checkNameUniqueness(String name) {
        if (movementTypeRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.MOVEMENT_TYPE_NAME_DUPLICATED);
        }
    }
}
