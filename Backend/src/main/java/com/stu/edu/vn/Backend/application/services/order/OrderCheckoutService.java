package com.stu.edu.vn.Backend.application.services.order;
import com.stu.edu.vn.Backend.application.services.auth.CustomerRankService;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.model.CartDetail;
import com.stu.edu.vn.Backend.domain.model.CustomerRank;
import com.stu.edu.vn.Backend.domain.model.DiscountCode;
import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.domain.model.OrderDetail;
import com.stu.edu.vn.Backend.domain.model.OrderDiscount;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.domain.repository.CartDetailRepository;
import com.stu.edu.vn.Backend.domain.repository.CartRepository;
import com.stu.edu.vn.Backend.domain.repository.DiscountCodeRepository;
import com.stu.edu.vn.Backend.domain.repository.OrderDiscountRepository;
import com.stu.edu.vn.Backend.domain.repository.OrderRepository;
import com.stu.edu.vn.Backend.domain.repository.PaymentMethodRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderDetailCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderResponse;
import com.stu.edu.vn.Backend.interfaces.dto.shipping.CalculateFeeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.shipping.CalculateFeeResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Xử lý checkout, giá, ưu đãi, tồn kho và tạo đơn của khách hàng.
@Service
@RequiredArgsConstructor
public class OrderCheckoutService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final ProductVariantRepository productVariantRepository;
    private final BranchRepository branchRepository;
    private final CartRepository cartRepository;
    private final CartDetailRepository cartDetailRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final OrderDiscountRepository orderDiscountRepository;
    private final OrderEmailService orderEmailService;
    private final ShippingService shippingService;
    private final CustomerRankService customerRankService;
    private final OrderMapper orderMapper;
    private final OrderQueryService orderQueryService;

    @Transactional
    // Tạo đơn hàng từ dữ liệu đã được backend kiểm tra và tính lại.
    public OrderResponse createOrder(OrderCreateRequest request) {
        // Bước 1: Xác thực khách hàng và phương thức thanh toán.
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
        paymentMethodRepository.findById(request.getPaymentMethodId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_METHOD_NOT_FOUND));
        // Bước 2: Khởi tạo đơn và tạo chi tiết theo giá hiện tại.
        Order order = orderMapper.requestToDomain(request);
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        CheckoutItems checkoutItems = createOrderDetails(order, request.getDetails());

        // Bước 3: Backend tự chọn chi nhánh và tính lại phí, không tin dữ liệu frontend gửi.
        CalculateFeeResponse shipping = calculateShipping(request, checkoutItems.totalAmount());
        Branch assignedBranch = branchRepository.findById(shipping.getBranchId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BRANCH_NOT_FOUND));
        // Bước 4: Tính tổng ưu đãi từ mã giảm giá và hạng thành viên.
        DiscountResult discount = calculateDiscount(
                request.getDiscountCode(),
                checkoutItems.totalAmount(),
                user
        );

        // Miễn phí vận chuyển khi hạng thành viên có đặc quyền.
        long shippingFee = shipping.getTotalFee();
        if (discount.freeShipping()) {
            shippingFee = 0L;
        }

        // Bước 5: Tính tổng thanh toán không nhỏ hơn không.
        BigDecimal finalAmount = checkoutItems.totalAmount()
                .subtract(discount.amount())
                .add(BigDecimal.valueOf(shippingFee))
                .max(BigDecimal.ZERO);

        // Gắn chi nhánh, tổng tiền và chi tiết vào đơn.
        order.setBranch(assignedBranch);
        order.setTotalAmount(finalAmount);
        order.setDetails(checkoutItems.details());

        // Bước 6: Lưu đơn và ghi nhận mã giảm giá đã áp dụng.
        Order savedOrder = orderRepository.save(order);
        saveAppliedDiscount(savedOrder, discount.code());
        // Chỉ xóa giỏ sau khi đơn đã được lưu thành công.
        clearCart(request.getUserId());

        // Bước 7: Map response trong transaction để nạp đủ quan hệ.
        OrderResponse response = orderQueryService.toResponse(savedOrder);

        // Gửi email xác nhận sau khi chuẩn bị response hoàn chỉnh.
        sendConfirmationEmail(
                response,
                user,
                request,
                checkoutItems.totalAmount(),
                shippingFee,
                discount.amount()
        );
        return response;
    }

    // Tạo chi tiết đơn, trừ tồn kho và tính tổng tiền hàng.
    private CheckoutItems createOrderDetails(
            Order order,
            List<OrderDetailCreateRequest> requests) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderDetail> details = new ArrayList<>();

        // Xử lý từng biến thể theo giá và tồn kho từ backend.
        for (OrderDetailCreateRequest request : requests) {
            ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));

            // Từ chối đặt hàng khi biến thể không đủ số lượng khả dụng.
            if (variant.getQuantity() < request.getQuantity()) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK);
            }

            // Trừ tồn kho trước khi lưu chi tiết đơn hàng.
            decreaseStock(variant, request.getQuantity());

            // Ghi nhận giá mua tại thời điểm checkout.
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setVariant(variant);
            detail.setQuantity(request.getQuantity());
            detail.setPriceAtPurchase(variant.getListedPrice());
            details.add(detail);

            // Cộng thành tiền của dòng hiện tại vào tổng tiền hàng.
            totalAmount = totalAmount.add(
                    variant.getListedPrice().multiply(BigDecimal.valueOf(request.getQuantity()))
            );
        }
        return new CheckoutItems(details, totalAmount);
    }

    // Trừ tồn kho biến thể và xử lý xung đột cập nhật đồng thời.
    private void decreaseStock(ProductVariant variant, int quantity) {
        variant.setQuantity(variant.getQuantity() - quantity);
        try {
            productVariantRepository.save(variant);
        // Chuyển lỗi optimistic lock thành thông báo hết hàng dễ hiểu.
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new BusinessException(
                    ErrorCode.INSUFFICIENT_STOCK,
                    "Sản phẩm vừa được cập nhật bởi người khác, vui lòng thử lại."
            );
        }
    }

    // Tính tổng giảm giá từ mã khuyến mãi và hạng thành viên.
    private DiscountResult calculateDiscount(
            String discountCode,
            BigDecimal itemTotal,
            User user) {
        BigDecimal discountAmount = BigDecimal.ZERO;
        DiscountCode appliedDiscount = null;

        // Chỉ tra và áp dụng mã khi khách hàng có nhập code.
        if (discountCode != null && !discountCode.isBlank()) {
            appliedDiscount = discountCodeRepository
                    .findByCodeAndDeletedAtIsNull(discountCode.trim())
                    .orElseThrow(() -> new BusinessException(ErrorCode.DISCOUNT_NOT_FOUND));
            appliedDiscount.validateForApplication(itemTotal, LocalDate.now());
            discountAmount = calculateCodeDiscount(appliedDiscount, itemTotal);
        }

        CustomerRank rank = customerRankService.applyCurrentRank(user);
        discountAmount = discountAmount.add(
                customerRankService.calculateDiscount(rank, itemTotal)
        ).min(itemTotal);

        boolean freeShipping = rank != null
                && Boolean.TRUE.equals(rank.getIsFreeShipping());
        return new DiscountResult(discountAmount, appliedDiscount, freeShipping);
    }

    // Tạo yêu cầu phí chuẩn để checkout dùng cùng thuật toán Top 3 Haversine và GHN.
    private CalculateFeeResponse calculateShipping(
            OrderCreateRequest request,
            BigDecimal itemTotal) {
        Integer districtId;
        try {
            districtId = Integer.valueOf(request.getDistrictCode());
        // Chuyển mã quận huyện sai định dạng thành lỗi request dễ hiểu.
        } catch (NumberFormatException exception) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "Mã quận/huyện giao hàng không hợp lệ."
            );
        }
        if (request.getWardCode() == null || request.getWardCode().isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Mã phường/xã không được để trống.");
        }

        //gọi lấy phí ship
        CalculateFeeRequest shippingRequest = new CalculateFeeRequest();
        shippingRequest.setCustomerLat(request.getLatitude());
        shippingRequest.setCustomerLng(request.getLongitude());
        shippingRequest.setToDistrictId(districtId);
        shippingRequest.setToWardCode(request.getWardCode());
        shippingRequest.setServiceTypeId(2);
        shippingRequest.setInsuranceValue(itemTotal.max(BigDecimal.ZERO).longValue());
        shippingRequest.setHeight(10);
        shippingRequest.setLength(15);
        shippingRequest.setWidth(15);
        shippingRequest.setWeight(500);
        //gọi lấy phí ship
        CalculateFeeResponse response = shippingService.calculateFee(shippingRequest);
        if (response == null
                || response.getBranchId() == null
                || response.getTotalFee() == null
                || response.getTotalFee() < 0) {
            throw new BusinessException(ErrorCode.GHN_INTEGRATION_ERROR);
        }
        return response;
    }

    // Tính riêng số tiền giảm theo loại mã khuyến mãi.
    private BigDecimal calculateCodeDiscount(
            DiscountCode discountCode,
            BigDecimal itemTotal) {
        String typeCode = discountCode.getType().getCode();
        // Mã cố định giảm trực tiếp một số tiền.
        if (typeCode.startsWith("FIXED_AMOUNT")) {
            return discountCode.getDiscountValue();
        }
        // Mã phần trăm được giới hạn bởi mức giảm tối đa.
        if (typeCode.startsWith("PERCENTAGE")) {
            BigDecimal percentage = discountCode.getDiscountValue()
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal amount = itemTotal.multiply(percentage)
                    .setScale(2, RoundingMode.HALF_UP);

            if (discountCode.getMaxDiscountAmount() != null
                    && amount.compareTo(discountCode.getMaxDiscountAmount()) > 0) {
                return discountCode.getMaxDiscountAmount();
            }
            return amount;
        }
        return BigDecimal.ZERO;
    }

    // Ghi nhận quan hệ giữa đơn hàng và mã giảm giá đã dùng.
    private void saveAppliedDiscount(Order order, DiscountCode discountCode) {
        if (discountCode == null) {
            return;
        }
        // Tạo bản ghi liên kết phục vụ truy vết khuyến mãi.
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setOrder(order);
        orderDiscount.setDiscount(discountCode);
        orderDiscountRepository.save(orderDiscount);
    }

    // Xóa mềm toàn bộ dòng giỏ sau khi checkout thành công.
    private void clearCart(String userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            if (cart.getDetails() != null) {
                // Xóa từng dòng nhưng giữ lịch sử dữ liệu giỏ.
                for (CartDetail detail : cart.getDetails()) {
                    cartDetailRepository.softDeleteById(detail.getId());
                }
            }
        });
    }

    // Gửi email xác nhận với đầy đủ tổng tiền và địa chỉ giao hàng.
    private void sendConfirmationEmail(
            OrderResponse response,
            User user,
            OrderCreateRequest request,
            BigDecimal itemTotal,
            long shippingFee,
            BigDecimal discountAmount) {
        orderEmailService.sendOrderConfirmationEmail(
                response,
                user.getEmail(),
                user.getFullName(),
                itemTotal,
                BigDecimal.valueOf(shippingFee),
                discountAmount,
                user.getFullName(),
                user.getPhoneNumber(),
                request.getShippingAddress(),
                response.getPaymentMethod() != null
                        ? response.getPaymentMethod().getName()
                        : null
        );
    }

    // Gom chi tiết đơn và tổng tiền hàng trong quá trình checkout.
    private record CheckoutItems(
            List<OrderDetail> details,
            BigDecimal totalAmount) {
    }

    // Gom số tiền giảm, mã đã dùng và đặc quyền miễn phí ship.
    private record DiscountResult(
            BigDecimal amount,
            DiscountCode code,
            boolean freeShipping) {
    }
}
