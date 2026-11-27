package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.WatchType;
import com.stu.edu.vn.Backend.domain.repository.WatchTypeRepository;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.CreateWatchTypeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.WatchTypeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.UpdateWatchTypeRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.WatchTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Quản lý danh mục đối tượng sử dụng của đồng hồ.
@Service
@RequiredArgsConstructor
public class WatchTypeService {

    private final WatchTypeRepository watchTypeRepository;
    private final WatchTypeMapper watchTypeMapper;

    // Lấy danh sách loại đồng hồ theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<WatchTypeResponse> getAllWatchTypes(int page, int size) {
        PageResult<WatchType> watchTypePage = watchTypeRepository.findAll(page, size);

        List<WatchTypeResponse> responseList = watchTypePage.getData()
                .stream()
                .map(watchTypeMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                watchTypePage.getCurrentPage(),
                watchTypePage.getTotalPages(),
                watchTypePage.getTotalElements()
        );
    }

    // Tìm loại đồng hồ theo tên.
    @Transactional(readOnly = true)
    public PageResult<WatchTypeResponse> searchWatchTypes(String name, int page, int size) {
        PageResult<WatchType> watchTypePage = watchTypeRepository.search(name, page, size);

        List<WatchTypeResponse> responseList = watchTypePage.getData()
                .stream()
                .map(watchTypeMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                watchTypePage.getCurrentPage(),
                watchTypePage.getTotalPages(),
                watchTypePage.getTotalElements()
        );
    }

    // Lấy chi tiết loại đồng hồ theo mã.
    @Transactional(readOnly = true)
    public WatchTypeResponse getWatchTypeById(String id) {
        WatchType watchType = findWatchTypeOrThrow(id);
        return watchTypeMapper.domainToResponse(watchType);
    }

    // Tạo loại đồng hồ sau khi kiểm tra tên duy nhất.
    @Transactional
    public WatchTypeResponse createWatchType(CreateWatchTypeRequest request) {
        WatchType watchType = watchTypeMapper.requestToDomain(request);
        watchType.setId(UUID.randomUUID().toString());

        validateForCreation(watchType);

        WatchType savedWatchType = watchTypeRepository.save(watchType);
        return watchTypeMapper.domainToResponse(savedWatchType);
    }

    // Cập nhật loại đồng hồ hiện có.
    @Transactional
    public WatchTypeResponse updateWatchType(String id, UpdateWatchTypeRequest request) {
        WatchType existingWatchType = findWatchTypeOrThrow(id);

        WatchType updatedWatchType = new WatchType(existingWatchType.getId(), existingWatchType.getName());
        watchTypeMapper.updateDomainFromRequest(request, updatedWatchType);

        validateForUpdate(existingWatchType, updatedWatchType);

        watchTypeMapper.updateDomainFromRequest(request, existingWatchType);
        WatchType savedWatchType = watchTypeRepository.save(existingWatchType);
        return watchTypeMapper.domainToResponse(savedWatchType);
    }

    // Xóa mềm loại đồng hồ theo mã.
    @Transactional
    public void deleteWatchType(String id) {
        findWatchTypeOrThrow(id);
        watchTypeRepository.softDeleteById(id);
    }

    // Tìm loại đồng hồ hoặc báo lỗi không tồn tại.
    private WatchType findWatchTypeOrThrow(String id) {
        return watchTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.WATCH_TYPE_NOT_FOUND));
    }

    // Kiểm tra dữ liệu trước khi tạo mới.
    private void validateForCreation(WatchType entity) {
        checkNameUniqueness(entity.getName());
    }

    // Kiểm tra dữ liệu thay đổi trước khi cập nhật.
    private void validateForUpdate(WatchType existingEntity, WatchType updatedEntity) {
        boolean nameChanged = !existingEntity.getName().equalsIgnoreCase(updatedEntity.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedEntity.getName());
        }
    }

    // Bảo đảm tên loại đồng hồ không bị trùng.
    private void checkNameUniqueness(String name) {
        if (watchTypeRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.WATCH_TYPE_NAME_DUPLICATED);
        }
    }
}
