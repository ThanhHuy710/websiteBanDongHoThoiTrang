package com.stu.edu.vn.Backend.application.services.order;
import com.stu.edu.vn.Backend.application.services.auth.CustomerRankService;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.domain.model.OrderDetail;
import com.stu.edu.vn.Backend.domain.model.OrderReturnCondition;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.domain.repository.ElectronicWarrantyRepository;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.domain.repository.OrderRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderFulfillRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderResponse;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderUpdateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderReturnItemRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.ProcessOrderReturnRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

// Điều phối trạng thái đơn, xuất serial, hoàn hàng và kích hoạt bảo hành.
@Service
@RequiredArgsConstructor
//duyệt đơn hàng
public class OrderFulfillmentService {

    private static final Map<String, Set<String>> ADMIN_STATUS_TRANSITIONS = Map.of(
            "PENDING", Set.of("CANCELLED"),
            "PAID", Set.of(),
            "PROCESSING", Set.of("SHIPPED", "CANCELLED"),
            "SHIPPED", Set.of("DELIVERED", "RETURNED"),
            "DELIVERED", Set.of(),
            "PAYMENT_FAILED", Set.of(),
            "CANCELLED", Set.of(),
            "RETURNED", Set.of(),
            "RESTOCKED", Set.of()
    );

    private static final Logger logger =
            LoggerFactory.getLogger(OrderFulfillmentService.class);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;
    private final InventorySerialRepository inventorySerialRepository;
    private final ElectronicWarrantyRepository electronicWarrantyRepository;
    private final OrderEmailService orderEmailService;
    private final CustomerRankService customerRankService;
    private final OrderQueryService orderQueryService;

    @Transactional
    // Cập nhật trạng thái đơn theo luồng quản trị và xử lý tác động kho.
    public OrderResponse updateOrderStatus(String id, OrderUpdateRequest request) {

        //tìm order
        Order order = findOrderOrThrow(id);
        String oldStatus = order.getStatus();
        String newStatus = request.getStatus().trim().toUpperCase();

        // Chỉ cho phép các bước chuyển trạng thái nằm trong state machine đơn hàng.
        validateOrderTransition(oldStatus, newStatus);

        // Xác định đơn chuyển sang trạng thái hủy hoặc giao thất bại.
        boolean cancellingOrder = "CANCELLED".equalsIgnoreCase(newStatus);
        // Xác định đơn trước đó vẫn còn trong luồng xử lý.
        // Hoàn tài nguyên kho khi đơn đang hoạt động bị hủy hoặc giao thất bại.
        if (cancellingOrder) {
            // Đơn chưa xuất kho chỉ cần hoàn số lượng đã giữ lúc checkout.
            if ("PENDING".equalsIgnoreCase(oldStatus)) {
                restorePendingOrderQuantities(order);
            // Đơn đã xuất kho phải hoàn cả serial vật lý và số lượng bán được.
            } else if ("PROCESSING".equalsIgnoreCase(oldStatus)) {
                restoreFulfilledOrderSerialsAndQuantities(order);
            }
        }

        // Ghi trạng thái mới và lý do hủy nếu có.
        order.setStatus(newStatus);
        if (request.getCancelReason() != null) {
            order.setCancelReason(request.getCancelReason());
        }

        // Lưu đơn trước khi thực hiện các tác vụ hậu xử lý.
        Order savedOrder = orderRepository.save(order);
        //cập nhật hạng của khách hàng nếu thành công
        // Khi giao thành công, cộng chi tiêu và tính lại hạng khách hàng.
        if ("DELIVERED".equalsIgnoreCase(newStatus)
                || "DELIVERED".equalsIgnoreCase(oldStatus)) {
            customerRankService.recalculateUserRank(savedOrder.getUserId());
        }

        // Kích hoạt bảo hành khi đơn được giao thành công.
        OrderResponse response = orderQueryService.toResponse(savedOrder);
        // Kích hoạt bảo hành điện tử một lần khi đơn vừa giao thành công.
        if ("DELIVERED".equalsIgnoreCase(newStatus)
                && !"DELIVERED".equalsIgnoreCase(oldStatus)) {
            activateWarrantiesForOrder(savedOrder);
        }

        // Gửi thông báo khi đơn bắt đầu vận chuyển.
        // Chỉ gửi email vận chuyển tại thời điểm trạng thái vừa chuyển sang SHIPPED.
        if ("SHIPPED".equalsIgnoreCase(newStatus)
                && !"SHIPPED".equalsIgnoreCase(oldStatus)) {
            sendShippedEmail(savedOrder, response);
        }
        return response;
    }

    @Transactional
    // Cập nhật kết quả thanh toán chỉ từ luồng xác minh IPN của cổng thanh toán.
    public void updatePaymentStatus(String id, String paymentStatus, String failureReason) {
        Order order = findOrderOrThrow(id);
        String normalizedStatus = paymentStatus == null
                ? ""
                : paymentStatus.trim().toUpperCase();

        // Chỉ đơn đang chờ thanh toán mới được nhận kết quả từ VNPay.
        if (!"PENDING".equalsIgnoreCase(order.getStatus())
                || !("PAID".equals(normalizedStatus)
                || "PAYMENT_FAILED".equals(normalizedStatus))) {
            throw new BusinessException(
                    ErrorCode.INVALID_ORDER_STATUS_TRANSITION,
                    "Không thể cập nhật kết quả thanh toán " + normalizedStatus
                            + " cho đơn đang ở trạng thái " + order.getStatus() + "."
            );
        }

        // Thanh toán thất bại phải giải phóng số lượng đã giữ lúc checkout.
        if ("PAYMENT_FAILED".equals(normalizedStatus)) {
            restorePendingOrderQuantities(order);
            order.setCancelReason(failureReason);
        }
        order.setStatus(normalizedStatus);
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    // Lấy danh sách đơn giao thất bại đang chờ kiểm kho.
    public PageResult<OrderResponse> getReturnedOrders(
            String actor,
            int page,
            int size) {
        User employee = resolveReturnEmployee(actor);
        return orderQueryService.advancedSearch(
                employee.getBranchId(),
                null,
                "RETURNED",
                "desc",
                page,
                size
        );
    }

    @Transactional(readOnly = true)
    // Lấy chi tiết đơn hoàn trong phạm vi chi nhánh của nhân viên.
    public OrderResponse getReturnedOrder(String orderId, String actor) {
        User employee = resolveReturnEmployee(actor);
        Order order = findOrderOrThrow(orderId);
        validateReturnOrderAccess(order, employee);
        requireReturnedStatus(order);
        validatePhysicalSerialAssignments(order);
        return orderQueryService.toResponse(order);
    }

    @Transactional
    // Kiểm tra từng serial hoàn về và cập nhật lại tồn kho tương ứng.
    public OrderResponse processReturnedOrder(
            String orderId,
            String actor,
            ProcessOrderReturnRequest request) {
        User employee = resolveReturnEmployee(actor);
        Order order = findOrderOrThrow(orderId);
        validateReturnOrderAccess(order, employee);
        requireReturnedStatus(order);

        Map<String, String> expectedVariantBySerial = validatePhysicalSerialAssignments(order);
        Map<String, OrderReturnItemRequest> decisionsBySerial = mapReturnDecisions(request);
        if (!decisionsBySerial.keySet().equals(expectedVariantBySerial.keySet())) {
            throw new BusinessException(
                    ErrorCode.FULFILLMENT_MISMATCH,
                    "Phải kiểm tra đầy đủ và chính xác tất cả serial vật lý của đơn hoàn."
            );
        }

        List<InventorySerial> serials = inventorySerialRepository.findAllByIdsWithLock(
                new ArrayList<>(expectedVariantBySerial.keySet())
        );
        if (serials.size() != expectedVariantBySerial.size()) {
            throw new BusinessException(ErrorCode.INVENTORY_SERIAL_NOT_FOUND);
        }

        Map<String, Integer> intactQuantitiesByVariant = new HashMap<>();
        // Xử lý kết quả kiểm tra vật lý của từng serial hoàn về.
        for (InventorySerial serial : serials) {
            String expectedVariantId = expectedVariantBySerial.get(serial.getId());
            if (!Objects.equals(expectedVariantId, serial.getVariantId())) {
                throw new BusinessException(
                        ErrorCode.FULFILLMENT_MISMATCH,
                        "Serial không thuộc đúng biến thể đã bán trong đơn hàng."
                );
            }
            if (serial.getLifeCycleStatus() != InventorySerialStatus.SOLD) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_ERROR,
                        "Serial " + serial.getSerialNumber() + " không còn ở trạng thái đã bán."
                );
            }

            OrderReturnItemRequest decision = decisionsBySerial.get(serial.getId());
            // Serial nguyên vẹn được nhập lại kho và cộng tồn bán được.
            if (decision.getCondition() == OrderReturnCondition.INTACT) {
                serial.setLifeCycleStatus(InventorySerialStatus.IN_STOCK);
                intactQuantitiesByVariant.merge(serial.getVariantId(), 1, Integer::sum);
            } else {
                if (decision.getNote() == null || decision.getNote().isBlank()) {
                    throw new BusinessException(
                            ErrorCode.VALIDATION_ERROR,
                            "Sản phẩm hỏng hóc bắt buộc phải có ghi chú nguyên nhân."
                    );
                }
                serial.setLifeCycleStatus(InventorySerialStatus.DAMAGED);
            }
        }

        inventorySerialRepository.saveAll(serials);
        restoreVariantQuantities(intactQuantitiesByVariant);
        order.setStatus("RESTOCKED");
        Order savedOrder = orderRepository.save(order);

        long damagedCount = decisionsBySerial.values().stream()
                .filter(item -> item.getCondition() == OrderReturnCondition.DAMAGED)
                .count();
        logger.info(
                "Processed returned order {} by employee {}: intact={}, damaged={}",
                orderId,
                employee.getId(),
                decisionsBySerial.size() - damagedCount,
                damagedCount
        );
        return orderQueryService.toResponse(savedOrder);
    }

    @Transactional
    // Chỉ cho khách hàng thực hiện các chuyển trạng thái được phép.
    public OrderResponse updateCustomerOrderStatus(
            String id,
            OrderUpdateRequest request) {
        String requestedStatus = request.getStatus().trim().toUpperCase();
        return switch (requestedStatus) {
            case "CANCELLED" -> updateCancelStatusOrder(id);
            case "RECEIVED" -> confirmOrderReceived(id);
            default -> throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Khách hàng chỉ được phép hủy đơn đang chờ xử lý "
                            + "hoặc xác nhận đã nhận đơn đang giao."
            );
        };
    }

    @Transactional
    // Hủy đơn đang chờ và hoàn lại tồn kho đã giữ.
    public OrderResponse updateCancelStatusOrder(String id) {
        Order order = findOrderOrThrow(id);
        // Khách hàng chỉ được hủy đơn đang chờ xử lý.
        if (!"PENDING".equalsIgnoreCase(order.getStatus())) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Chỉ có thể hủy đơn hàng đang ở trạng thái PENDING."
            );
        }

        order.setStatus("CANCELLED");
        order.setCancelReason("Khách hàng hủy đơn");
        restorePendingOrderQuantities(order);
        return orderQueryService.toResponse(orderRepository.save(order));
    }

    @Transactional
    // Xác nhận khách đã nhận đơn đang vận chuyển.
    public OrderResponse confirmOrderReceived(String id) {
        Order order = findOrderOrThrow(id);
        // Khách hàng chỉ được xác nhận nhận đơn đang vận chuyển.
        if (!"SHIPPED".equalsIgnoreCase(order.getStatus())) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Chỉ có thể xác nhận đã nhận hàng cho đơn đang giao."
            );
        }

        order.setStatus("DELIVERED");
        Order savedOrder = orderRepository.save(order);
        customerRankService.recalculateUserRank(savedOrder.getUserId());
        activateWarrantiesForOrder(savedOrder);
        return orderQueryService.toResponse(savedOrder);
    }

    @Transactional
    // Xóa mềm đơn hàng theo mã.
    public void deleteOrder(String id) {
        Order order = findOrderOrThrow(id);
        orderRepository.softDeleteById(id);
        if ("DELIVERED".equalsIgnoreCase(order.getStatus())) {
            customerRankService.recalculateUserRank(order.getUserId());
        }
    }

    @Transactional
    // Duyệt đơn, khóa serial vật lý và chuyển sang trạng thái xử lý.
    public OrderResponse fulfillOrder(OrderFulfillRequest request) {
        Order order = findOrderOrThrow(request.getOrderId());
        // Cho phép duyệt cả đơn COD đang chờ và đơn online đã thanh toán.
        if (!("PENDING".equalsIgnoreCase(order.getStatus())
                || "PAID".equalsIgnoreCase(order.getStatus()))) {
            throw new BusinessException(ErrorCode.ORDER_NOT_PENDING);
        }

        User operator = userRepository.findById(request.getAdminId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
        if (operator.getBranchId() != null
                && !operator.getBranchId().equals(request.getBranchId())) {
            throw new BusinessException(ErrorCode.CROSS_BRANCH_FULFILLMENT);
        }

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BRANCH_NOT_FOUND));
        List<InventorySerial> serials =
                inventorySerialRepository.findAllBySerialNumbersWithLock(
                        request.getSerialCodes()
                );

        validateSerials(serials, request, branch.getWarehouseId());
        Map<String, List<InventorySerial>> serialsByVariant = serials.stream()
                .collect(Collectors.groupingBy(InventorySerial::getVariantId));
        validateFulfillmentQuantities(order, serialsByVariant);

        serials.forEach(serial ->
                serial.setLifeCycleStatus(InventorySerialStatus.SOLD));
        inventorySerialRepository.saveAll(serials);

        order.setStatus("PROCESSING");
        order.setDetails(splitOrderDetails(order, serialsByVariant));
        return orderQueryService.toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    // Lấy serial khả dụng của biến thể tại chi nhánh xử lý đơn.
    public List<String> getAvailableSerialsForFulfillment(
            String branchId,
            String variantId) {
        String warehouseId = null;
        if (branchId != null && !"default".equals(branchId)) {
            warehouseId = branchRepository.findById(branchId)
                    .map(Branch::getWarehouseId)
                    .orElse(null);
        }

        List<InventorySerial> serials = warehouseId != null
                ? inventorySerialRepository.findAvailableByVariantAndWarehouse(
                        variantId,
                        warehouseId,
                        InventorySerialStatus.IN_STOCK
                )
                : inventorySerialRepository.findByVariantIdAndStatus(
                        variantId,
                        InventorySerialStatus.IN_STOCK
                );
        return serials.stream()
                .map(InventorySerial::getSerialNumber)
                .toList();
    }
    // Kiểm tra serial được chọn khớp biến thể, kho và trạng thái.
    private void validateSerials(
            List<InventorySerial> serials,
            OrderFulfillRequest request,
            String branchWarehouseId) {
        if (serials.size() != request.getSerialCodes().size()) {
            logger.error(
                    "SERIAL_NOT_IN_STOCK: found={}, requested={}",
                    serials.size(),
                    request.getSerialCodes().size()
            );
            throw new BusinessException(ErrorCode.SERIAL_NOT_IN_STOCK);
        }

        // Kiểm tra từng serial còn trong kho và thuộc đúng chi nhánh xử lý.
        for (InventorySerial serial : serials) {
            if (serial.getLifeCycleStatus() != InventorySerialStatus.IN_STOCK) {
                logger.error(
                        "SERIAL_NOT_IN_STOCK: serial={} status={}",
                        serial.getSerialNumber(),
                        serial.getLifeCycleStatus()
                );
                throw new BusinessException(ErrorCode.SERIAL_NOT_IN_STOCK);
            }
            if (!branchWarehouseId.equals(serial.getWarehouseId())) {
                logger.error(
                        "CROSS_BRANCH_FULFILLMENT: serial={} warehouse={} expected={}",
                        serial.getSerialNumber(),
                        serial.getWarehouseId(),
                        branchWarehouseId
                );
                throw new BusinessException(ErrorCode.CROSS_BRANCH_FULFILLMENT);
            }
        }
    }
    // Kiểm tra số serial được chọn đủ cho từng dòng đơn hàng.
    private void validateFulfillmentQuantities(
            Order order,
            Map<String, List<InventorySerial>> serialsByVariant) {
        Map<String, Integer> requiredQuantities = order.getDetails().stream()
                .collect(Collectors.toMap(
                        OrderDetail::getVariantId,
                        OrderDetail::getQuantity,
                        Integer::sum
                ));

        if (requiredQuantities.size() != serialsByVariant.size()) {
            logger.error(
                    "FULFILLMENT_MISMATCH: requiredVariants={} providedVariants={}",
                    requiredQuantities.keySet(),
                    serialsByVariant.keySet()
            );
            throw new BusinessException(ErrorCode.FULFILLMENT_MISMATCH);
        }

        for (Map.Entry<String, Integer> entry : requiredQuantities.entrySet()) {
            List<InventorySerial> variantSerials =
                    serialsByVariant.get(entry.getKey());
            if (variantSerials == null
                    || variantSerials.size() != entry.getValue()) {
                throw new BusinessException(ErrorCode.FULFILLMENT_MISMATCH);
            }
        }
    }
    // Tách dòng số lượng thành từng dòng gắn một serial vật lý.
    private List<OrderDetail> splitOrderDetails(
            Order order,
            Map<String, List<InventorySerial>> serialsByVariant) {
        List<OrderDetail> splitDetails = new ArrayList<>();
        // Tách từng dòng đơn thành các sản phẩm vật lý độc lập.
        for (OrderDetail original : order.getDetails()) {
            List<InventorySerial> variantSerials =
                    serialsByVariant.get(original.getVariantId());

            for (int index = 0; index < original.getQuantity(); index++) {
                OrderDetail split = new OrderDetail();
                split.setOrder(order);
                split.setVariant(original.getVariant());
                split.setQuantity(1);
                split.setPriceAtPurchase(original.getPriceAtPurchase());
                split.setPhysicalSerial(variantSerials.get(index));
                split.setDeletedAt(original.getDeletedAt());
                splitDetails.add(split);
            }
        }
        return splitDetails;
    }
    // Kích hoạt bảo hành điện tử cho các serial đã bán.
    private void activateWarrantiesForOrder(Order order) {
        if (order.getDetails() == null) {
            return;
        }

        // Sinh bảo hành cho từng chi tiết đã được gắn serial vật lý.
        for (OrderDetail detail : order.getDetails()) {
            if (detail.getPhysicalSerialId() == null
                    || electronicWarrantyRepository.existsBySerialId(
                            detail.getPhysicalSerialId())) {
                continue;
            }

            ProductVariant variant = productVariantRepository
                    .findById(detail.getVariantId())
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.PRODUCT_VARIANT_NOT_FOUND
                    ));
            Product product = productRepository.findById(variant.getProductId())
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.PRODUCT_NOT_FOUND
                    ));
            int warrantyMonths = product.getWarrantyMonths() != null
                    ? product.getWarrantyMonths()
                    : 0;

            if (warrantyMonths > 0) {
                ElectronicWarranty warranty = new ElectronicWarranty();
                warranty.setBuyerUser(order.getUser());
                warranty.setSerial(detail.getPhysicalSerial());
                warranty.setActivationDate(LocalDate.now());
                warranty.setExpirationDate(
                        LocalDate.now().plusMonths(warrantyMonths)
                );
                electronicWarrantyRepository.save(warranty);
            }
        }
    }

    // Gửi email thông báo khi đơn được bàn giao vận chuyển.
    private void sendShippedEmail(Order order, OrderResponse response) {
        userRepository.findById(order.getUserId()).ifPresent(user ->
                orderEmailService.sendOrderShippedEmail(
                        response,
                        user.getEmail(),
                        user.getFullName(),
                        user.getFullName(),
                        user.getPhoneNumber(),
                        order.getShippingAddress(),
                        "Giao Hàng Nhanh (GHN)"
                )
        );
    }

    // Hoàn số lượng biến thể của đơn bị hủy trước khi xuất serial.
    private void restorePendingOrderQuantities(Order order) {
        if (order.getDetails() == null) {
            return;
        }
        Map<String, Integer> quantitiesByVariant = order.getDetails().stream()
                .collect(Collectors.toMap(
                        OrderDetail::getVariantId,
                        OrderDetail::getQuantity,
                        Integer::sum
                ));
        restoreVariantQuantities(quantitiesByVariant);
    }

    // Hoàn serial và số lượng của đơn đã được xuất kho.
    private void restoreFulfilledOrderSerialsAndQuantities(Order order) {
        if (order.getDetails() == null || order.getDetails().isEmpty()) {
            return;
        }

        List<String> serialIds = order.getDetails().stream()
                .map(OrderDetail::getPhysicalSerialId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (serialIds.size() != order.getDetails().size()) {
            throw new BusinessException(
                    ErrorCode.FULFILLMENT_MISMATCH,
                    "Đơn hàng đã xử lý nhưng thiếu serial vật lý để hoàn kho."
            );
        }

        List<InventorySerial> serials =
                inventorySerialRepository.findAllByIds(serialIds);
        if (serials.size() != serialIds.size()) {
            throw new BusinessException(ErrorCode.INVENTORY_SERIAL_NOT_FOUND);
        }

        Map<String, Integer> quantitiesByVariant = new HashMap<>();
        // Chỉ phục hồi serial đang ở trạng thái đã bán.
        for (InventorySerial serial : serials) {
            if (serial.getLifeCycleStatus() == InventorySerialStatus.SOLD) {
                serial.setLifeCycleStatus(InventorySerialStatus.IN_STOCK);
                quantitiesByVariant.merge(serial.getVariantId(), 1, Integer::sum);
            }
        }
        inventorySerialRepository.saveAll(serials);
        restoreVariantQuantities(quantitiesByVariant);
    }

    // Cộng lại số lượng biến thể theo số serial được phục hồi.
    private void restoreVariantQuantities(
            Map<String, Integer> quantitiesByVariant) {
        for (Map.Entry<String, Integer> entry
                : quantitiesByVariant.entrySet()) {
            ProductVariant variant = productVariantRepository
                    .findById(entry.getKey())
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.PRODUCT_VARIANT_NOT_FOUND
                    ));
            variant.setQuantity(variant.getQuantity() + entry.getValue());
            try {
                productVariantRepository.save(variant);
            // Chuyển xung đột cập nhật tồn kho thành lỗi nghiệp vụ.
            } catch (ObjectOptimisticLockingFailureException exception) {
                throw new BusinessException(
                        ErrorCode.INSUFFICIENT_STOCK,
                        "Sản phẩm vừa được cập nhật bởi người khác, "
                                + "vui lòng thử lại."
                );
            }
        }
    }

    // Kiểm tra trạng thái đích theo state machine và chặn bỏ qua nghiệp vụ serial.
    private void validateOrderTransition(String oldStatus, String newStatus) {
        String normalizedOldStatus = oldStatus == null ? "" : oldStatus.trim().toUpperCase();
        Set<String> allowedStatuses = ADMIN_STATUS_TRANSITIONS.get(normalizedOldStatus);
        if (allowedStatuses == null || !allowedStatuses.contains(newStatus)) {
            throw new BusinessException(
                    ErrorCode.INVALID_ORDER_STATUS_TRANSITION,
                    "Không thể chuyển trạng thái đơn hàng từ "
                            + normalizedOldStatus + " sang " + newStatus + "."
            );
        }
    }

    // Xác định nhân viên thực hiện kiểm kho hàng hoàn.
    private User resolveReturnEmployee(String actor) {
        User employee = userRepository.findById(actor)
                .or(() -> userRepository.findByUsername(actor))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
        if (!("ADMIN".equals(employee.getRole()) || "STAFF".equals(employee.getRole()))
                || employee.getBranchId() == null) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Nhân viên xử lý hàng hoàn phải được gán chi nhánh."
            );
        }
        return employee;
    }

    // Giới hạn nhân viên xử lý đơn hoàn thuộc đúng chi nhánh.
    private void validateReturnOrderAccess(Order order, User employee) {
        if (order.getBranchId() == null
                || !order.getBranchId().equals(employee.getBranchId())) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Đơn hoàn không thuộc chi nhánh của nhân viên."
            );
        }
    }

    // Bảo đảm đơn đang ở trạng thái hoàn hàng trước khi nhập kho.
    private void requireReturnedStatus(Order order) {
        if (!"RETURNED".equalsIgnoreCase(order.getStatus())) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Đơn hàng không ở trạng thái chờ kiểm tra hàng hoàn."
            );
        }
    }

    // Thu thập và kiểm tra serial vật lý đã gắn vào chi tiết đơn.
    private Map<String, String> validatePhysicalSerialAssignments(Order order) {
        if (order.getDetails() == null || order.getDetails().isEmpty()) {
            throw new BusinessException(ErrorCode.FULFILLMENT_MISMATCH);
        }

        Map<String, String> expectedVariantBySerial = new HashMap<>();
        // Kiểm tra mỗi chi tiết tương ứng đúng một serial vật lý.
        for (OrderDetail detail : order.getDetails()) {
            if (detail.getQuantity() == null
                    || detail.getQuantity() != 1
                    || detail.getPhysicalSerialId() == null
                    || detail.getVariantId() == null
                    || expectedVariantBySerial.put(detail.getPhysicalSerialId(), detail.getVariantId()) != null) {
                throw new BusinessException(
                        ErrorCode.FULFILLMENT_MISMATCH,
                        "Chi tiết đơn hoàn thiếu hoặc trùng serial vật lý."
                );
            }
        }
        return expectedVariantBySerial;
    }

    // Chuẩn hóa quyết định nguyên vẹn hoặc hỏng theo từng serial hoàn.
    private Map<String, OrderReturnItemRequest> mapReturnDecisions(
            ProcessOrderReturnRequest request) {
        Map<String, OrderReturnItemRequest> decisions = new HashMap<>();
        // Lập bảng quyết định xử lý theo mã serial do nhân viên nhập.
        for (OrderReturnItemRequest item : request.getItems()) {
            if (item.getSerialId() == null
                    || item.getSerialId().isBlank()
                    || item.getCondition() == null
                    || decisions.put(item.getSerialId(), item) != null) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_ERROR,
                        "Danh sách kiểm tra có serial trống, trùng hoặc chưa chọn tình trạng."
                );
            }
        }
        if (new HashSet<>(decisions.keySet()).size() != decisions.size()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Serial kiểm tra bị trùng.");
        }
        return decisions;
    }

    // Tìm đơn hàng hoặc báo lỗi không tồn tại.
    private Order findOrderOrThrow(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ORDER_NOT_FOUND
                ));
    }
}
