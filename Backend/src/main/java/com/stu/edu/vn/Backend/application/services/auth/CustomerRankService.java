package com.stu.edu.vn.Backend.application.services.auth;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.CustomerRank;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.CustomerRankRepository;
import com.stu.edu.vn.Backend.domain.repository.OrderRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.CreateCustomerRankRequest;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.CustomerRankResponse;
import com.stu.edu.vn.Backend.interfaces.dto.customerrank.UpdateCustomerRankRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.CustomerRankMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

// Quản lý cấu hình hạng thành viên và tự động xác định hạng theo chi tiêu.
@Service
@RequiredArgsConstructor
public class CustomerRankService {

    private final CustomerRankRepository customerRankRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final CustomerRankMapper customerRankMapper;

    // Lấy danh sách hạng thành viên theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<CustomerRankResponse> getAll(int page, int size) {
        validatePagination(page, size);
        PageResult<CustomerRank> result = customerRankRepository.findAll(page, size);
        return new PageResult<>(
                result.getData().stream().map(customerRankMapper::domainToResponse).toList(),
                result.getCurrentPage(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    // Lấy chi tiết một hạng thành viên.
    @Transactional(readOnly = true)
    public CustomerRankResponse getById(String id) {
        return customerRankMapper.domainToResponse(findOrThrow(id));
    }

    // Tạo hạng thành viên sau khi kiểm tra tên và ngưỡng duy nhất.
    @Transactional
    public CustomerRankResponse create(CreateCustomerRankRequest request) {
        String normalizedName = request.getName().trim();
        validateUnique(null, normalizedName, request.getMinSpend());

        CustomerRank rank = customerRankMapper.requestToDomain(request);
        rank.setName(normalizedName);
        rank.validate();

        return customerRankMapper.domainToResponse(customerRankRepository.save(rank));
    }

    // Cập nhật cấu hình hạng thành viên hiện có.
    @Transactional
    public CustomerRankResponse update(String id, UpdateCustomerRankRequest request) {
        CustomerRank rank = findOrThrow(id);
        String normalizedName = request.getName().trim();
        validateUnique(id, normalizedName, request.getMinSpend());

        customerRankMapper.updateDomainFromRequest(request, rank);
        rank.setName(normalizedName);
        rank.validate();

        return customerRankMapper.domainToResponse(customerRankRepository.save(rank));
    }

    // Xóa mềm hạng chưa được gán cho khách hàng.
    @Transactional
    public void delete(String id) {
        findOrThrow(id);
        // Không cho xóa hạng đang được khách hàng sử dụng.
        if (userRepository.existsByRankId(id)) {
            throw new BusinessException(
                    ErrorCode.CUSTOMER_RANK_IN_USE,
                    "Không thể xóa hạng đang được gán cho khách hàng."
            );
        }
        customerRankRepository.softDeleteById(id);
    }

    // Chọn hạng cao nhất mà tổng chi tiêu hiện tại đạt được.
    @Transactional(readOnly = true)
    public Optional<CustomerRank> resolveRank(BigDecimal totalSpent) {
        BigDecimal safeTotalSpent = totalSpent == null ? BigDecimal.ZERO : totalSpent;
        return customerRankRepository.findAllOrderByMinSpendDesc().stream()
                .filter(rank -> safeTotalSpent.compareTo(rank.getMinSpend()) >= 0)
                .findFirst();
    }

    // Tính số tiền ưu đãi theo phần trăm của hạng thành viên.
    public BigDecimal calculateDiscount(CustomerRank rank, BigDecimal itemTotal) {
        // Không áp dụng ưu đãi khi hạng hoặc tỷ lệ giảm không hợp lệ.
        if (rank == null
                || itemTotal == null
                || rank.getDiscountPercent() == null
                || rank.getDiscountPercent().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return itemTotal
                .multiply(rank.getDiscountPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    // Đồng bộ hạng hiện tại của người dùng nếu ngưỡng chi tiêu thay đổi.
    @Transactional
    public CustomerRank applyCurrentRank(User user) {
        CustomerRank resolvedRank = resolveRank(user.getTotalSpent()).orElse(null);
        String currentRankId = user.getRankId();
        String resolvedRankId = resolvedRank != null ? resolvedRank.getId() : null;
        // Chỉ ghi dữ liệu khi hạng thực tế khác hạng đang lưu.
        if (!java.util.Objects.equals(currentRankId, resolvedRankId)) {
            user.setRank(resolvedRank);
            userRepository.save(user);
        }
        return resolvedRank;
    }

    // Tính lại tổng chi tiêu từ đơn đã giao và cập nhật hạng người dùng.
    @Transactional
    public void recalculateUserRank(String userId) {
        if (userId == null) {
            return;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
        user.setTotalSpent(orderRepository.sumDeliveredAmountByUserId(userId));
        user.setRank(resolveRank(user.getTotalSpent()).orElse(null));
        userRepository.save(user);
    }

    // Bảo đảm tên và ngưỡng chi tiêu không trùng với hạng khác.
    private void validateUnique(String id, String name, BigDecimal minSpend) {
        boolean duplicateName = id == null
                ? customerRankRepository.existsByName(name)
                : customerRankRepository.existsByNameAndIdNot(name, id);
        // Tên hạng phải duy nhất trong hệ thống.
        if (duplicateName) {
            throw new BusinessException(ErrorCode.CUSTOMER_RANK_NAME_DUPLICATED);
        }

        boolean duplicateThreshold = id == null
                ? customerRankRepository.existsByMinSpend(minSpend)
                : customerRankRepository.existsByMinSpendAndIdNot(minSpend, id);
        // Mỗi ngưỡng chi tiêu chỉ được cấu hình cho một hạng.
        if (duplicateThreshold) {
            throw new BusinessException(ErrorCode.CUSTOMER_RANK_THRESHOLD_DUPLICATED);
        }
    }

    // Tìm hạng hoạt động hoặc báo lỗi không tồn tại.
    private CustomerRank findOrThrow(String id) {
        return customerRankRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_RANK_NOT_FOUND));
    }

    // Giới hạn tham số phân trang trong phạm vi API cho phép.
    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phân trang không hợp lệ.");
        }
    }
}
