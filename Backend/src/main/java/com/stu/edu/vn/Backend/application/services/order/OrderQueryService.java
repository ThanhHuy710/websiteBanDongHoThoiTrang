package com.stu.edu.vn.Backend.application.services.order;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.domain.repository.OrderRepository;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Cung cấp các truy vấn đọc và mapping response của đơn hàng.
@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Transactional(readOnly = true)
    // Lấy danh sách đơn theo phạm vi chi nhánh.
    public PageResult<OrderResponse> getAllOrders(String branchId, int page, int size) {
        return mapPage(orderRepository.searchOrders(branchId, null, null, page, size));
    }

    @Transactional(readOnly = true)
    // Tìm đơn theo từ khóa, trạng thái, chi nhánh và sắp xếp.
    public PageResult<OrderResponse> advancedSearch(
            String branchId,
            String customerName,
            String status,
            String sortDirection,
            int page,
            int size) {
        return mapPage(orderRepository.searchOrdersAdvanced(
                branchId,
                status,
                customerName,
                sortDirection,
                page,
                size
        ));
    }

    @Transactional(readOnly = true)
    // Lấy lịch sử đơn hàng của một khách hàng.
    public PageResult<OrderResponse> getOrdersByUserId(String userId, int page, int size) {
        return mapPage(orderRepository.findByUserId(userId, page, size));
    }

    @Transactional(readOnly = true)
    // Lấy chi tiết đơn hàng theo mã.
    public OrderResponse getOrderById(String id) {
        return toResponse(findOrderOrThrow(id));
    }

    @Transactional(readOnly = true)
    // Kiểm tra người dùng có sở hữu đơn hàng hay không.
    public boolean isOrderOwner(String orderId, String userId) {
        if (orderId == null || userId == null) {
            return false;
        }
        return orderRepository.findById(orderId)
                .map(Order::getUserId)
                .filter(userId::equals)
                .isPresent();
    }

    // Map domain đơn hàng sang response dùng chung.
    public OrderResponse toResponse(Order order) {
        return orderMapper.domainToResponse(order);
    }

    // Tìm đơn hàng hoặc báo lỗi không tồn tại.
    private Order findOrderOrThrow(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
    }

    // Map trang đơn hàng sang trang response.
    private PageResult<OrderResponse> mapPage(PageResult<Order> orderPage) {
        List<OrderResponse> responses = orderPage.getData().stream()
                .map(this::toResponse)
                .toList();

        return new PageResult<>(
                responses,
                orderPage.getCurrentPage(),
                orderPage.getTotalPages(),
                orderPage.getTotalElements()
        );
    }
}
