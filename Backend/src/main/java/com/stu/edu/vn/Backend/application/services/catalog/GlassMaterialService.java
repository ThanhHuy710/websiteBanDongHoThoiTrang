package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.GlassMaterial;
import com.stu.edu.vn.Backend.domain.repository.GlassMaterialRepository;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.CreateGlassMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.GlassMaterialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.UpdateGlassMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.GlassMaterialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Quản lý danh mục chất liệu kính của đồng hồ.
@Service
@RequiredArgsConstructor
public class GlassMaterialService {

    private final GlassMaterialRepository glassMaterialRepository;
    private final GlassMaterialMapper glassMaterialMapper;

    // Lấy danh sách chất liệu kính theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<GlassMaterialResponse> getAllGlassMaterials(int page, int size) {
        PageResult<GlassMaterial> pageResult = glassMaterialRepository.findAll(page, size);

        List<GlassMaterialResponse> responseList = pageResult.getData()
                .stream()
                .map(glassMaterialMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Tìm chất liệu kính theo tên.
    @Transactional(readOnly = true)
    public PageResult<GlassMaterialResponse> searchGlassMaterials(String name, int page, int size) {
        PageResult<GlassMaterial> pageResult = glassMaterialRepository.search(name, page, size);

        List<GlassMaterialResponse> responseList = pageResult.getData()
                .stream()
                .map(glassMaterialMapper::domainToResponse)
                .toList();

        return new PageResult<>(
                responseList,
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }

    // Lấy chi tiết chất liệu kính theo mã.
    @Transactional(readOnly = true)
    public GlassMaterialResponse getGlassMaterialById(String id) {
        GlassMaterial glassMaterial = findGlassMaterialOrThrow(id);
        return glassMaterialMapper.domainToResponse(glassMaterial);
    }

    // Tạo chất liệu kính sau khi kiểm tra tên duy nhất.
    @Transactional
    public GlassMaterialResponse createGlassMaterial(CreateGlassMaterialRequest request) {
        GlassMaterial glassMaterial = glassMaterialMapper.requestToDomain(request);
        glassMaterial.setId(UUID.randomUUID().toString());

        validateForCreation(glassMaterial);

        GlassMaterial savedGlassMaterial = glassMaterialRepository.save(glassMaterial);
        return glassMaterialMapper.domainToResponse(savedGlassMaterial);
    }

    // Cập nhật chất liệu kính hiện có.
    @Transactional
    public GlassMaterialResponse updateGlassMaterial(String id, UpdateGlassMaterialRequest request) {
        GlassMaterial existingGlassMaterial = findGlassMaterialOrThrow(id);

        GlassMaterial updatedGlassMaterial = new GlassMaterial(existingGlassMaterial.getId(), existingGlassMaterial.getName());
        glassMaterialMapper.updateDomainFromRequest(request, updatedGlassMaterial);

        validateForUpdate(existingGlassMaterial, updatedGlassMaterial);

        glassMaterialMapper.updateDomainFromRequest(request, existingGlassMaterial);
        GlassMaterial savedGlassMaterial = glassMaterialRepository.save(existingGlassMaterial);
        return glassMaterialMapper.domainToResponse(savedGlassMaterial);
    }

    // Xóa mềm chất liệu kính theo mã.
    @Transactional
    public void deleteGlassMaterial(String id) {
        findGlassMaterialOrThrow(id);
        glassMaterialRepository.softDeleteById(id);
    }

    // Tìm chất liệu kính hoặc báo lỗi không tồn tại.
    private GlassMaterial findGlassMaterialOrThrow(String id) {
        return glassMaterialRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.GLASS_MATERIAL_NOT_FOUND));
    }

    // Kiểm tra dữ liệu trước khi tạo mới.
    private void validateForCreation(GlassMaterial entity) {
        checkNameUniqueness(entity.getName());
    }

    // Kiểm tra dữ liệu thay đổi trước khi cập nhật.
    private void validateForUpdate(GlassMaterial existingEntity, GlassMaterial updatedEntity) {
        boolean nameChanged = !existingEntity.getName().equalsIgnoreCase(updatedEntity.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedEntity.getName());
        }
    }

    // Bảo đảm tên chất liệu kính không bị trùng.
    private void checkNameUniqueness(String name) {
        if (glassMaterialRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.GLASS_MATERIAL_NAME_DUPLICATED);
        }
    }
}
