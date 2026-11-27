package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.StrapMaterial;
import com.stu.edu.vn.Backend.domain.repository.StrapMaterialRepository;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.CreateStrapMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.StrapMaterialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.UpdateStrapMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.StrapMaterialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Quản lý danh mục chất liệu dây của biến thể đồng hồ.
@Service
@RequiredArgsConstructor
public class StrapMaterialService {

    private final StrapMaterialRepository strapMaterialRepository;
    private final StrapMaterialMapper strapMaterialMapper;

    // Lấy danh sách chất liệu dây theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<StrapMaterialResponse> getAllStrapMaterials(int page, int size) {
        PageResult<StrapMaterial> pageResult = strapMaterialRepository.findAll(page, size);

        List<StrapMaterialResponse> responseList = pageResult.getData()
                .stream()
                .map(strapMaterialMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Lấy chi tiết chất liệu dây theo mã.
    @Transactional(readOnly = true)
    public StrapMaterialResponse getStrapMaterialById(String id) {
        StrapMaterial strapMaterial = findStrapMaterialOrThrow(id);
        return strapMaterialMapper.domainToResponse(strapMaterial);
    }

    // Tạo chất liệu dây sau khi kiểm tra tên duy nhất.
    @Transactional
    public StrapMaterialResponse createStrapMaterial(CreateStrapMaterialRequest request) {
        StrapMaterial strapMaterial = strapMaterialMapper.requestToDomain(request);
        strapMaterial.setId(UUID.randomUUID().toString());

        validateForCreation(strapMaterial);

        StrapMaterial savedStrapMaterial = strapMaterialRepository.save(strapMaterial);
        return strapMaterialMapper.domainToResponse(savedStrapMaterial);
    }

    // Cập nhật chất liệu dây hiện có.
    @Transactional
    public StrapMaterialResponse updateStrapMaterial(String id, UpdateStrapMaterialRequest request) {
        StrapMaterial existingStrapMaterial = findStrapMaterialOrThrow(id);

        StrapMaterial updatedStrapMaterial = new StrapMaterial(existingStrapMaterial.getId(), existingStrapMaterial.getName());
        strapMaterialMapper.updateDomainFromRequest(request, updatedStrapMaterial);

        validateForUpdate(existingStrapMaterial, updatedStrapMaterial);

        strapMaterialMapper.updateDomainFromRequest(request, existingStrapMaterial);
        StrapMaterial savedStrapMaterial = strapMaterialRepository.save(existingStrapMaterial);
        return strapMaterialMapper.domainToResponse(savedStrapMaterial);
    }

    // Xóa mềm chất liệu dây theo mã.
    @Transactional
    public void deleteStrapMaterial(String id) {
        findStrapMaterialOrThrow(id);
        strapMaterialRepository.softDeleteById(id);
    }

    // Tìm chất liệu dây hoặc báo lỗi không tồn tại.
    private StrapMaterial findStrapMaterialOrThrow(String id) {
        return strapMaterialRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.STRAP_MATERIAL_NOT_FOUND));
    }

    // Kiểm tra dữ liệu trước khi tạo mới.
    private void validateForCreation(StrapMaterial entity) {
        checkNameUniqueness(entity.getName());
    }

    // Kiểm tra dữ liệu thay đổi trước khi cập nhật.
    private void validateForUpdate(StrapMaterial existingEntity, StrapMaterial updatedEntity) {
        boolean nameChanged = !existingEntity.getName().equalsIgnoreCase(updatedEntity.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedEntity.getName());
        }
    }

    // Bảo đảm tên chất liệu dây không bị trùng.
    private void checkNameUniqueness(String name) {
        if (strapMaterialRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.STRAP_MATERIAL_NAME_DUPLICATED);
        }
    }
}
