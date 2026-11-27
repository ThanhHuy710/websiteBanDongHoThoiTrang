package com.stu.edu.vn.Backend.application.services.order;

import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.Cart;
import com.stu.edu.vn.Backend.domain.model.CartDetail;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.CartDetailRepository;
import com.stu.edu.vn.Backend.domain.repository.CartRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartItemRequest;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartResponse;
import com.stu.edu.vn.Backend.interfaces.dto.cart.UpdateCartItemRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.CartMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Quản lý giỏ hàng, đồng bộ giỏ khách và chỉ trả sản phẩm còn hợp lệ.
@Service
@RequiredArgsConstructor
//giỏ hàng
public class CartService {

    private final CartRepository cartRepository;
    private final CartDetailRepository cartDetailRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CartMapper cartMapper;

    // Lấy giỏ hàng hiện tại của người dùng.
    @Transactional
    public CartResponse getMyCart(String userId) {
        User user = findUserOrThrow(userId);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createEmptyCart(user));

        return buildCartResponse(cart);
    }

    // Thêm biến thể vào giỏ hoặc cộng số lượng dòng đã có.
    @Transactional
    public CartResponse addCartItem(String userId, CartItemRequest request) {
        User user = findUserOrThrow(userId);

        // Xác thực ProductVariant tồn tại
        ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));
        //kiểm tra cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createEmptyCart(user));

        // Phòng vệ: Đảm bảo danh sách details luôn là ArrayList khả biến (mutable)
        if (cart.getDetails() == null) {
            cart.setDetails(new ArrayList<>());
        } else {
            cart.setDetails(new ArrayList<>(cart.getDetails()));
        }

        // Chỉ tìm trong các item chưa bị soft-delete
        CartDetail existingDetail = cart.getDetails().stream()
                .filter(detail -> detail.getVariant().getId().equals(request.getVariantId())
                        && !isDeleted(detail))
                .findFirst()
                .orElse(null);

        // Cộng số lượng khi biến thể đã tồn tại trong giỏ.
        if (existingDetail != null) {
            existingDetail.setQuantity(existingDetail.getQuantity() + request.getQuantity());
        } else {
            CartDetail newDetail = new CartDetail(
                    null,
                    cart.getId(),
                    variant,
                    request.getQuantity()
            );
            cart.getDetails().add(newDetail);
        }

        Cart savedCart = cartRepository.save(cart);
        return buildCartResponse(savedCart);
    }


    // Cập nhật số lượng một dòng giỏ hàng thuộc đúng người dùng.
    @Transactional
    public CartResponse updateCartItem(String userId, String detailId, UpdateCartItemRequest request) {
        findUserOrThrow(userId);

        CartDetail detail = cartDetailRepository.findById(detailId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_DETAIL_NOT_FOUND));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_NOT_FOUND));

        // Kiểm tra quyền sở hữu giỏ hàng
        if (!detail.getCartId().equals(cart.getId())) {
            throw new BusinessException(ErrorCode.CART_DETAIL_NOT_FOUND);
        }

        detail.setQuantity(request.getQuantity());
        cartDetailRepository.save(detail);

        // Nạp lại giỏ hàng đầy đủ từ DB
        Cart updatedCart = cartRepository.findById(cart.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_NOT_FOUND));

        return buildCartResponse(updatedCart);
    }

    // Xóa mềm một dòng khỏi giỏ hàng của người dùng.
    @Transactional
    public void removeCartItem(String userId, String detailId) {
        findUserOrThrow(userId);

        CartDetail detail = cartDetailRepository.findById(detailId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_DETAIL_NOT_FOUND));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_NOT_FOUND));

        // Kiểm tra quyền sở hữu giỏ hàng
        if (!detail.getCartId().equals(cart.getId())) {
            throw new BusinessException(ErrorCode.CART_DETAIL_NOT_FOUND);
        }

        cartDetailRepository.softDeleteById(detailId);
    }

    // Gộp giỏ khách vào giỏ tài khoản sau khi đăng nhập.
    @Transactional
    public CartResponse syncCart(String userId, List<CartItemRequest> requestList) {
        User user = findUserOrThrow(userId);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createEmptyCart(user));

        // Phòng vệ: Đảm bảo danh sách details luôn là ArrayList khả biến (mutable)
        if (cart.getDetails() == null) {
            cart.setDetails(new ArrayList<>());
        } else {
            cart.setDetails(new ArrayList<>(cart.getDetails()));
        }

        // Gộp từng biến thể và cộng số lượng nếu đã tồn tại.
        for (CartItemRequest request : requestList) {
            // Bỏ qua nếu số lượng không hợp lệ
            if (request.getQuantity() == null || request.getQuantity() <= 0) {
                continue;
            }

            // Chỉ merge nếu ProductVariant tồn tại thực tế trong DB
            ProductVariant variant = productVariantRepository.findById(request.getVariantId()).orElse(null);
            if (variant == null) {
                continue;
            }

            // Chỉ tìm trong các item active (chưa bị soft-delete)
            CartDetail existingDetail = cart.getDetails().stream()
                    .filter(detail -> detail.getVariant().getId().equals(request.getVariantId())
                            && !isDeleted(detail))
                    .findFirst()
                    .orElse(null);

            if (existingDetail != null) {
                existingDetail.setQuantity(existingDetail.getQuantity() + request.getQuantity());
            } else {
                CartDetail newDetail = new CartDetail(
                        null,
                        cart.getId(),
                        variant,
                        request.getQuantity()
                );
                cart.getDetails().add(newDetail);
            }
        }

        Cart savedCart = cartRepository.save(cart);
        return buildCartResponse(savedCart);
    }

    // Tìm người dùng sở hữu giỏ hoặc báo lỗi không tồn tại.
    private User findUserOrThrow(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
    }

    /**
     * Kiểm tra xem một CartDetail domain có đang bị soft-delete không.
     * (CartDetail domain có field deletedAt)
     */
    // Xác định dòng giỏ đã bị xóa mềm.
    private boolean isDeleted(CartDetail detail) {
        return detail.getDeletedAt() != null;
    }

    // Khởi tạo giỏ rỗng cho người dùng chưa có giỏ.
    private Cart createEmptyCart(User user) {
        Cart cart = new Cart();
        cart.setUser(user);
        cart.setDetails(new ArrayList<>());
        return cartRepository.save(cart);
    }

    /**
     * Dẹt phẳng dữ liệu chi tiết giỏ hàng và bổ sung thông tin từ Product và ProductVariant.
     * Chỉ trả về các sản phẩm và biến thể hợp lệ hoạt động.
     */
    // Lọc dòng hợp lệ và map giỏ sang response an toàn.
    private CartResponse buildCartResponse(Cart cart) {
        CartResponse response = cartMapper.domainToResponse(cart);
        List<CartDetailResponse> detailResponses = new ArrayList<>();

        if (cart.getDetails() != null) {
            for (CartDetail detail : cart.getDetails()) {
                // Chỉ trả về các item active (chưa bị soft-delete)
                if (isDeleted(detail)) continue;

                detailResponses.add(cartMapper.domainToResponse(detail));
            }
        }

        response.setDetails(detailResponses);
        return response;
    }
}
