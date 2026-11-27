package com.stu.edu.vn.Backend.interfaces.rest;

import java.util.List;

import com.stu.edu.vn.Backend.application.services.order.OrderService;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderResponse;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderUpdateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderFulfillRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.ProcessOrderReturnRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Orders",
        description = "Endpoints for checking out and managing customer orders. Responses are wrapped in ApiResponse envelope."
)
@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(
            summary = "Get all orders with pagination",
            description = "Returns a paginated list of all active orders in the system."
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<PageResult<OrderResponse>>> getAllOrders(
            @RequestParam(required = false) String branchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<OrderResponse> result = orderService.getAllOrders(branchId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all orders successfully.", result));
    }

    @Operation(
            summary = "Advanced search and filter orders",
            description = "Search by customer name, filter by status, and sort by date."
    )
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<PageResult<OrderResponse>>> advancedSearch(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<OrderResponse> result = orderService.advancedSearch(branchId, customerName, status, sortDirection, page, size);
        return ResponseEntity.ok(ApiResponse.success("Advanced search retrieved successfully.", result));
    }

    @Operation(
            summary = "Get orders by user ID",
            description = "Returns a paginated list of orders for a specific user."
    )
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<PageResult<OrderResponse>>> getOrdersByUserId(
            @Parameter(description = "UUID of the user", required = true)
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<OrderResponse> result = orderService.getOrdersByUserId(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved user orders successfully.", result));
    }

    @Operation(
            summary = "Get order by ID",
            description = "Returns a single order with detailed line items."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or @orderService.isOrderOwner(#id, authentication.name)")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @Parameter(description = "UUID of the order", required = true)
            @PathVariable String id) {
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success("Order retrieved successfully.", response));
    }

    @Operation(
            summary = "Checkout / Place a new order",
            description = "Creates an order for the authenticated customer."
    )
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER') and #request.userId == authentication.name")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderCreateRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully.", response));
    }

    @Operation(
            summary = "Update order status",
            description = "Updates the status of an existing order (e.g., PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED)."
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @Parameter(description = "UUID of the order to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody OrderUpdateRequest request) {
        OrderResponse response = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Order status updated successfully.", response));
    }

    @Operation(
            summary = "Customer update order status",
            description = "Allows the order owner to cancel a pending order or confirm receipt of a shipped order."
    )
    @PutMapping("/{id}/customer-status")
    @PreAuthorize("hasRole('CUSTOMER') and @orderService.isOrderOwner(#id, authentication.name)")
    public ResponseEntity<ApiResponse<OrderResponse>> updateCustomerOrderStatus(
            @Parameter(description = "UUID of the customer's order", required = true)
            @PathVariable String id,
            @Valid @RequestBody OrderUpdateRequest request) {
        OrderResponse response = orderService.updateCustomerOrderStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Customer order status updated successfully.", response));
    }

    @Operation(
            summary = "Soft delete an order",
            description = "Soft-deletes the order by setting its deleted_at timestamp."
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(
            @Parameter(description = "UUID of the order to delete", required = true)
            @PathVariable String id) {
        orderService.deleteOrder(id);
        return ResponseEntity.ok(ApiResponse.success("Order deleted successfully."));
    }

    @Operation(
            summary = "Fulfill an order",
            description = "Fulfills a pending order by verifying bottom serial numbers, updating serial lifecycle statuses to SOLD, and moving the order status to PROCESSING."
    )
    @PostMapping("/fulfill")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> fulfillOrder(
            @Valid @RequestBody OrderFulfillRequest request) {
        OrderResponse response = orderService.fulfillOrder(request);
        return ResponseEntity.ok(ApiResponse.success("Duyệt đơn hàng và xuất kho thành công.", response));
    }

    @Operation(
            summary = "Get available serials for order fulfillment",
            description = "Returns a list of IN_STOCK serial numbers at a specific branch for a given variant."
    )
    @GetMapping("/available-serials")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableSerials(
            @RequestParam String branchId,
            @RequestParam String variantId) {
        List<String> serials = orderService.getAvailableSerialsForFulfillment(branchId, variantId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách mã Serial khả dụng thành công.", serials));
    }
    @Operation(summary = "Get returned orders awaiting warehouse verification")
    @GetMapping("/returns")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<PageResult<OrderResponse>>> getReturnedOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<OrderResponse> result = orderService.getReturnedOrders(
                authentication.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đơn hoàn thành công.", result));
    }

    @Operation(summary = "Get a returned order with its physical serials")
    @GetMapping("/returns/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> getReturnedOrder(
            @PathVariable String orderId,
            Authentication authentication) {
        OrderResponse result = orderService.getReturnedOrder(orderId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết đơn hoàn thành công.", result));
    }

    @Operation(summary = "Inspect and restock every serial of a returned order")
    @PostMapping("/returns/{orderId}/process")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> processReturnedOrder(
            @PathVariable String orderId,
            Authentication authentication,
            @Valid @RequestBody ProcessOrderReturnRequest request) {
        OrderResponse result = orderService.processReturnedOrder(
                orderId, authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Kiểm tra và nhập kho hàng hoàn thành công.", result));
    }
}
