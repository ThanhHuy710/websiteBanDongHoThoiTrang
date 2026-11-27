package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.order.CartService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartItemRequest;
import com.stu.edu.vn.Backend.interfaces.dto.cart.CartResponse;
import com.stu.edu.vn.Backend.interfaces.dto.cart.UpdateCartItemRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Carts",
        description = "Cart management endpoints. Temporary authentication via X-User-Id header."
)
@RestController
@RequestMapping("/v1/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(
            summary = "Get user cart",
            description = "Retrieves the current user's cart including items, or creates an empty cart if none exists."
    )
    @GetMapping("/me")
    @PreAuthorize("#userId == authentication.name")
    public ResponseEntity<ApiResponse<CartResponse>> getMyCart(
            @Parameter(description = "Temporary user ID header", required = true)
            @RequestHeader("X-User-Id") String userId) {
        CartResponse response = cartService.getMyCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Giỏ hàng tải thành công.", response));
    }

    @Operation(
            summary = "Add item to cart",
            description = "Adds a product variant to the cart. Increments quantity if variant already exists in cart."
    )
    @PostMapping("/items")
    @PreAuthorize("#userId == authentication.name")
    public ResponseEntity<ApiResponse<CartResponse>> addCartItem(
            @Parameter(description = "Temporary user ID header", required = true)
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CartItemRequest request) {
        CartResponse response = cartService.addCartItem(userId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Sản phẩm đã được thêm vào giỏ hàng.", response));
    }

    @Operation(
            summary = "Update cart item quantity",
            description = "Updates the quantity of a specific cart item detail to a fixed amount."
    )
    @PutMapping("/items/{detailId}")
    @PreAuthorize("#userId == authentication.name")
    public ResponseEntity<ApiResponse<CartResponse>> updateCartItem(
            @Parameter(description = "Temporary user ID header", required = true)
            @RequestHeader("X-User-Id") String userId,
            @Parameter(description = "UUID of the cart detail", required = true)
            @PathVariable String detailId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        CartResponse response = cartService.updateCartItem(userId, detailId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật số lượng sản phẩm thành công.", response));
    }

    @Operation(
            summary = "Remove cart item",
            description = "Deletes a specific product variant line item from the user's cart."
    )
    @DeleteMapping("/items/{detailId}")
    @PreAuthorize("#userId == authentication.name")
    public ResponseEntity<ApiResponse<Void>> removeCartItem(
            @Parameter(description = "Temporary user ID header", required = true)
            @RequestHeader("X-User-Id") String userId,
            @Parameter(description = "UUID of the cart detail to remove", required = true)
            @PathVariable String detailId) {
        cartService.removeCartItem(userId, detailId);
        return ResponseEntity.ok(ApiResponse.success("Xóa sản phẩm khỏi giỏ hàng thành công."));
    }

    @Operation(
            summary = "Sync cart from local storage",
            description = "Synchronizes and merges a list of items from frontend local storage into the user's persistent database cart."
    )
    @PostMapping("/sync")
    @PreAuthorize("#userId == authentication.name")
    public ResponseEntity<ApiResponse<CartResponse>> syncCart(
            @Parameter(description = "Temporary user ID header", required = true)
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody List<CartItemRequest> request) {
        CartResponse response = cartService.syncCart(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Đồng bộ giỏ hàng thành công.", response));
    }
}
