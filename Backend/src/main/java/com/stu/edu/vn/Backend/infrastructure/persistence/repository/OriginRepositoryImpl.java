package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Origin;
import com.stu.edu.vn.Backend.domain.repository.OriginRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OriginEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.OriginEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OriginRepositoryImpl implements OriginRepository {

    private final OriginJpaRepository originJpaRepository;
    private final OriginEntityMapper originEntityMapper;

    @Override
    public PageResult<Origin> findAll(int page, int size) {
        // Tạo đối tượng Pageable từ tham số phân trang
        Pageable pageable = PageRequest.of(page, size);

        // Truy vấn chỉ lấy bản ghi có deleted_at IS NULL
        Page<OriginEntity> entityPage = originJpaRepository.findAllByDeletedAtIsNull(pageable);

        // Chuyển đổi từng OriginEntity sang Origin (Domain Model)
        List<Origin> domainList = originEntityMapper.listEntityToDomain(entityPage.getContent());

        // Đóng gói kết quả vào PageResult của Domain – không trả về Spring's Page
        return new PageResult<>(
                domainList,
                entityPage.getNumber(),       // chỉ số trang hiện tại (0-indexed)
                entityPage.getTotalPages(),    // tổng số trang
                entityPage.getTotalElements()  // tổng số phần tử toàn bộ tập kết quả
        );
    }

    @Override
    public Optional<Origin> findById(String id) {
        Optional<OriginEntity> optionalEntity = originJpaRepository.findByIdAndDeletedAtIsNull(id);
        Optional<Origin> optionalDomain = optionalEntity.map(entity -> originEntityMapper.entityToDomain(entity));
        return optionalDomain;
    }

    @Override
    public boolean existsByCountryName(String countryName) {
        return originJpaRepository.existsByCountryNameAndDeletedAtIsNull(countryName);
    }

    @Override
    public Origin save(Origin origin) {
        OriginEntity entityToSave = originEntityMapper.domainToEntity(origin);
        OriginEntity savedEntity = originJpaRepository.save(entityToSave);
        return originEntityMapper.entityToDomain(savedEntity);
    }

    @Override
    public void softDeleteById(String id) {
        originJpaRepository.softDeleteById(id);
    }
}
