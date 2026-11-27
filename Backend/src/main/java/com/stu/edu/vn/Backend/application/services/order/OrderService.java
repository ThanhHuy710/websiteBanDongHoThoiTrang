package com.stu.edu.vn.Backend.application.services.order;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderFulfillRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderResponse;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderUpdateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.ProcessOrderReturnRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// Facade giữ contract cũ và điều phối ba service chuyên trách của đơn hàng.
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderQueryService orderQueryService;
    private final OrderCheckoutService orderCheckoutService;
    private final OrderFulfillmentService orderFulfillmentService;

    // Chuyển truy vấn danh sách đơn sang service đọc.
    public PageResult<OrderResponse> getAllOrders(
            String branchId,
            int page,
            int size) {
        return orderQueryService.getAllOrders(branchId, page, size);
    }

    // Chuyển truy vấn tìm kiếm nâng cao sang service đọc.
    public PageResult<OrderResponse> advancedSearch(
            String branchId,
            String customerName,
            String status,
            String sortDirection,
            int page,
            int size) {
        return orderQueryService.advancedSearch(
                branchId,
                customerName,
                status,
                sortDirection,
                page,
                size
        );
    }

    // Chuyển truy vấn lịch sử khách hàng sang service đọc.
    public PageResult<OrderResponse> getOrdersByUserId(
            String userId,
            int page,
            int size) {
        return orderQueryService.getOrdersByUserId(userId, page, size);
    }

    // Chuyển truy vấn chi tiết đơn sang service đọc.
    public OrderResponse getOrderById(String id) {
        return orderQueryService.getOrderById(id);
    }

    // Kiểm tra quyền sở hữu đơn qua service đọc.
    public boolean isOrderOwner(String orderId, String userId) {
        return orderQueryService.isOrderOwner(orderId, userId);
    }

    // Chuyển luồng đặt hàng sang service checkout.
    public OrderResponse createOrder(OrderCreateRequest request) {
        return orderCheckoutService.createOrder(request);
    }

    // Chuyển cập nhật trạng thái quản trị sang service fulfillment.
    public OrderResponse updateOrderStatus(
            String id,
            OrderUpdateRequest request) {
        return orderFulfillmentService.updateOrderStatus(id, request);
    }

    // Chuyển cập nhật trạng thái khách hàng sang service fulfillment.
    public OrderResponse updateCustomerOrderStatus(
            String id,
            OrderUpdateRequest request) {
        return orderFulfillmentService.updateCustomerOrderStatus(id, request);
    }

    // Chuyển yêu cầu hủy đơn sang service fulfillment.
    public OrderResponse updateCancelStatusOrder(String id) {
        return orderFulfillmentService.updateCancelStatusOrder(id);
    }

    // Chuyển xác nhận nhận hàng sang service fulfillment.
    public OrderResponse confirmOrderReceived(String id) {
        return orderFulfillmentService.confirmOrderReceived(id);
    }

    // Chuyển yêu cầu xóa mềm đơn sang service fulfillment.
    public void deleteOrder(String id) {
        orderFulfillmentService.deleteOrder(id);
    }

    // Chuyển luồng duyệt xuất kho sang service fulfillment.
    public OrderResponse fulfillOrder(OrderFulfillRequest request) {
        return orderFulfillmentService.fulfillOrder(request);
    }

    // Lấy serial khả dụng phục vụ duyệt đơn.
    public List<String> getAvailableSerialsForFulfillment(
            String branchId,
            String variantId) {
        return orderFulfillmentService.getAvailableSerialsForFulfillment(
                branchId,
                variantId
        );
    }

    // Lấy danh sách đơn hoàn trong phạm vi nhân viên.
    public PageResult<OrderResponse> getReturnedOrders(String actor, int page, int size) {
        return orderFulfillmentService.getReturnedOrders(actor, page, size);
    }

    // Lấy chi tiết đơn hoàn để kiểm tra kho.
    public OrderResponse getReturnedOrder(String orderId, String actor) {
        return orderFulfillmentService.getReturnedOrder(orderId, actor);
    }

    // Chuyển xử lý nhập hàng hoàn sang service fulfillment.
    public OrderResponse processReturnedOrder(
            String orderId,
            String actor,
            ProcessOrderReturnRequest request) {
        return orderFulfillmentService.processReturnedOrder(orderId, actor, request);
    }
}
