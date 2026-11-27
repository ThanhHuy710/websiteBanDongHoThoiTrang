package com.stu.edu.vn.Backend.application.services.promotion;

import com.stu.edu.vn.Backend.domain.repository.DiscountTypeRepository;
import com.stu.edu.vn.Backend.interfaces.dto.discount.DiscountTypeResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.DiscountTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

// Cung cấp danh mục loại giảm giá cho form và bộ lọc.
@Service
@RequiredArgsConstructor
public class DiscountTypeService {
    
    private final DiscountTypeRepository discountTypeRepository;
    private final DiscountTypeMapper discountTypeMapper;

    // Lấy toàn bộ loại giảm giá và map sang response.
    public List<DiscountTypeResponse> getAllDiscountTypes() {
        return discountTypeRepository.findAllActive().stream()
                .map(discountTypeMapper::domainToResponse)
                .collect(Collectors.toList());
    }
}
