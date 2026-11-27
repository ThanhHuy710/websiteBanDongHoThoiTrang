package com.stu.edu.vn.Backend.application.services.catalog;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.Origin;
import com.stu.edu.vn.Backend.domain.repository.OriginRepository;
import com.stu.edu.vn.Backend.interfaces.dto.origin.CreateOriginRequest;
import com.stu.edu.vn.Backend.interfaces.dto.origin.OriginResponse;
import com.stu.edu.vn.Backend.interfaces.dto.origin.UpdateOriginRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.OriginMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;


// Quản lý danh mục quốc gia xuất xứ của thương hiệu.
@Service
@RequiredArgsConstructor
public class OriginService {


    /** Port repository – truy cập và lưu trữ dữ liệu. */
    private final OriginRepository originRepository;

    /** Domain Service – chứa toàn bộ quy tắc nghiệp vụ và bất biến của Origin. */
    /** MapStruct Mapper – chuyển đổi giữa DTO và Domain Model. */
    private final OriginMapper originMapper;


    // Lấy danh sách quốc gia xuất xứ theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<OriginResponse> getAllOrigins(int page, int size) {
        // Truy vấn từ repository với phân trang (chỉ lấy bản ghi chưa xóa mềm)
        PageResult<Origin> originPage = originRepository.findAll(page, size);

        // Chuyển đổi từng Origin (Domain Model) thành OriginResponse (DTO)
        List<OriginResponse> responseList = originPage.getData()
                .stream()
                .map(originMapper::domainToResponse)
                .toList();

        // Đóng gói vào PageResult<OriginResponse> để trả về cho Controller
        return new PageResult<>(
                responseList,
                originPage.getCurrentPage(),
                originPage.getTotalPages(),
                originPage.getTotalElements()
        );
    }

    // Lấy chi tiết quốc gia xuất xứ theo mã.
    @Transactional(readOnly = true)
    public OriginResponse getOriginById(String id) {
        Origin origin = findOriginOrThrow(id);
        return originMapper.domainToResponse(origin);
    }

    // Tạo quốc gia xuất xứ sau khi kiểm tra tên duy nhất.
    @Transactional
    public OriginResponse createOrigin(CreateOriginRequest request) {

        Origin origin = originMapper.requestToDomain(request);
        origin.setId(UUID.randomUUID().toString());


        validateForCreation(origin);


        Origin savedOrigin = originRepository.save(origin);
        return originMapper.domainToResponse(savedOrigin);
    }

    /**
     * Cập nhật toàn bộ thông tin một xuất xứ (PUT semantics).
     *
     * <p>Luồng thực thi: Lấy existing → xây dựng updated → validate → lưu.</p>
     *
     * @param id      mã UUID của xuất xứ cần cập nhật
     * @param request dữ liệu mới đã validate cú pháp bởi Controller
     * @return {@link OriginResponse} của xuất xứ sau khi cập nhật
     */
    // Cập nhật quốc gia xuất xứ hiện có.
    @Transactional
    public OriginResponse updateOrigin(String id, UpdateOriginRequest request) {

        Origin existingOrigin = findOriginOrThrow(id);


        Origin updatedOrigin = new Origin(existingOrigin.getId(), existingOrigin.getCountryName());
        originMapper.updateDomainFromRequest(request, updatedOrigin);


        validateForUpdate(existingOrigin, updatedOrigin);


        originMapper.updateDomainFromRequest(request, existingOrigin);
        Origin savedOrigin = originRepository.save(existingOrigin);
        return originMapper.domainToResponse(savedOrigin);
    }

    /**
     * Xóa mềm (Soft Delete) một xuất xứ.
     * Bản ghi vẫn tồn tại trong cơ sở dữ liệu nhưng bị đánh dấu là đã xóa.
     *
     * @param id mã UUID của xuất xứ cần xóa mềm
     * @throws BusinessException nếu không tìm thấy hoặc đã bị xóa mềm trước đó
     */
    // Xóa mềm quốc gia xuất xứ theo mã.
    @Transactional
    public void deleteOrigin(String id) {
        // Đảm bảo tài nguyên tồn tại và chưa bị xóa mềm trước khi thực hiện
        findOriginOrThrow(id);
        originRepository.softDeleteById(id);
    }

    // Tìm quốc gia xuất xứ hoặc báo lỗi không tồn tại.
    private Origin findOriginOrThrow(String id) {
        return originRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORIGIN_NOT_FOUND));
    }

    // Kiểm tra dữ liệu trước khi tạo mới.
    private void validateForCreation(Origin entity) {
        checkNameUniqueness(entity.getName());
    }

    // Kiểm tra dữ liệu thay đổi trước khi cập nhật.
    private void validateForUpdate(Origin existingEntity, Origin updatedEntity) {
        boolean nameChanged = !existingEntity.getName().equalsIgnoreCase(updatedEntity.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedEntity.getName());
        }
    }

    // Bảo đảm tên quốc gia không bị trùng.
    private void checkNameUniqueness(String name) {
        if (originRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.ORIGIN_NAME_DUPLICATED);
        }
    }
}
