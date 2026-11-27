package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.Brand;
import com.stu.edu.vn.Backend.domain.model.Origin;
import com.stu.edu.vn.Backend.domain.repository.BrandRepository;
import com.stu.edu.vn.Backend.domain.repository.OriginRepository;
import com.stu.edu.vn.Backend.domain.service.BrandDomainService;
import com.stu.edu.vn.Backend.interfaces.dto.brand.CreateBrandRequest;
import com.stu.edu.vn.Backend.interfaces.dto.brand.BrandResponse;
import com.stu.edu.vn.Backend.interfaces.dto.brand.UpdateBrandRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.BrandMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;


// Quản lý thương hiệu và liên kết nguồn gốc xuất xứ.
@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;
    private final OriginRepository originRepository;
    private final BrandDomainService brandDomainService;
    private final BrandMapper brandMapper;

    // Lấy danh sách thương hiệu kèm thông tin xuất xứ.
    @Transactional(readOnly = true)
    public PageResult<BrandResponse> getAllBrands(int page, int size) {
        // Lấy trang thương hiệu từ domain repository.
        PageResult<Brand> brandPage = brandRepository.findAll(page, size);

        // Chuyển từng thương hiệu sang response hiển thị.
        List<BrandResponse> responseList = brandPage.getData().stream()
                .map(brand -> {
                    // Map thương hiệu và quan hệ xuất xứ sang response.
                    BrandResponse response = brandMapper.domainToResponse(brand);
                    // Nạp xuất xứ tương ứng trong cùng transaction đọc.
                    originRepository.findById(brand.getOriginId())
                            .ifPresent(origin -> { });
                    return response;
                })
                .toList();

        return new PageResult<>(
                responseList,
                brandPage.getCurrentPage(),
                brandPage.getTotalPages(),
                brandPage.getTotalElements()
        );
    }

    // Tìm thương hiệu theo tên và phân trang.
    @Transactional(readOnly = true)
    public PageResult<BrandResponse> searchBrands(String name, int page, int size) {
        PageResult<Brand> brandPage = brandRepository.search(name, page, size);

        List<BrandResponse> responseList = brandPage.getData().stream()
                .map(brand -> {
                    BrandResponse response = brandMapper.domainToResponse(brand);
                    originRepository.findById(brand.getOriginId())
                            .ifPresent(origin -> { });
                    return response;
                })
                .toList();

        return new PageResult<>(
                responseList,
                brandPage.getCurrentPage(),
                brandPage.getTotalPages(),
                brandPage.getTotalElements()
        );
    }

    // Lấy chi tiết thương hiệu theo mã.
    @Transactional(readOnly = true)
    public BrandResponse getBrandById(String id) {
        Brand brand = findBrandOrThrow(id);
        BrandResponse response = brandMapper.domainToResponse(brand);
        originRepository.findById(brand.getOriginId())
                .ifPresent(origin -> { });
        return response;
    }

    // Tạo thương hiệu sau khi xác thực xuất xứ và dữ liệu duy nhất.
    @Transactional
    public BrandResponse createBrand(CreateBrandRequest request) {
        Brand brand = brandMapper.requestToDomain(request);
        brand.setId(UUID.randomUUID().toString());


        Origin origin = originRepository.findById(brand.getOriginId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORIGIN_NOT_FOUND));

        brandDomainService.validateForCreation(brand);

        Brand savedBrand = brandRepository.save(brand);
        BrandResponse response = brandMapper.domainToResponse(savedBrand);
        return response;
    }

    // Cập nhật thương hiệu và kiểm tra lại xuất xứ liên quan.
    @Transactional
    public BrandResponse updateBrand(String id, UpdateBrandRequest request) {
        Brand existingBrand = findBrandOrThrow(id);

        Brand updatedBrand = new Brand(
                existingBrand.getId(),
                existingBrand.getName(),
                existingBrand.getSlug(),
                existingBrand.getOrigin()
        );
        brandMapper.updateDomainFromRequest(request, updatedBrand);


        Origin origin = originRepository.findById(updatedBrand.getOriginId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORIGIN_NOT_FOUND));

        brandDomainService.validateForUpdate(existingBrand, updatedBrand);

        brandMapper.updateDomainFromRequest(request, existingBrand);
        Brand savedBrand = brandRepository.save(existingBrand);

        BrandResponse response = brandMapper.domainToResponse(savedBrand);
        return response;
    }

    // Xóa mềm thương hiệu theo mã.
    @Transactional
    public void deleteBrand(String id) {
        findBrandOrThrow(id);
        brandRepository.softDeleteById(id);
    }

    // Tìm thương hiệu hoạt động hoặc báo lỗi không tồn tại.
    private Brand findBrandOrThrow(String id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.BRAND_NOT_FOUND));
    }
}
