package com.stu.edu.vn.Backend.interfaces.rest.exception;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.Map;
import java.util.stream.Collectors;

//@RestControllerAdvice gom nhóm toàn bộ exception để xử lý
//GlobalExceptionHandler để thống nhất duy nhất 1 kiểu trả về
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    private static final Map<ErrorCode, HttpStatus> ERROR_CODE_HTTP_STATUS_MAP = Map.ofEntries(
            // ── 1xxx: Lỗi hệ thống ──
            Map.entry(ErrorCode.UNCATEGORIZED_EXCEPTION, HttpStatus.INTERNAL_SERVER_ERROR),
            Map.entry(ErrorCode.IDENTITY_PROVIDER_ERROR, HttpStatus.BAD_GATEWAY),
            Map.entry(ErrorCode.EMAIL_DELIVERY_FAILED,   HttpStatus.BAD_GATEWAY),

            // ── 2xxx: Lỗi dữ liệu đầu vào ──
            Map.entry(ErrorCode.INVALID_KEY,             HttpStatus.BAD_REQUEST),
            Map.entry(ErrorCode.INVALID_REQUEST,         HttpStatus.BAD_REQUEST),

            // ── 3xxx: Lỗi xác thực / phân quyền ──
            Map.entry(ErrorCode.UNAUTHENTICATED,         HttpStatus.UNAUTHORIZED),
            Map.entry(ErrorCode.UNAUTHORIZED,            HttpStatus.FORBIDDEN),
            Map.entry(ErrorCode.INVALID_CREDENTIALS,     HttpStatus.UNAUTHORIZED),

            // ── 4xxx: Lỗi không tìm thấy tài nguyên ──
            Map.entry(ErrorCode.USER_NOT_EXISTED,        HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.ORIGIN_NOT_FOUND,        HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.BRAND_NOT_FOUND,         HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.WATCH_TYPE_NOT_FOUND,    HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.MOVEMENT_TYPE_NOT_FOUND, HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.DIAL_SHAPE_NOT_FOUND,    HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.STYLE_NOT_FOUND,         HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.GLASS_MATERIAL_NOT_FOUND, HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.STRAP_MATERIAL_NOT_FOUND, HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.PRODUCT_NOT_FOUND,         HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.PRODUCT_VARIANT_NOT_FOUND, HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.CATEGORY_NOT_FOUND,        HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.CUSTOMER_RANK_NOT_FOUND,   HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.WARRANTY_RECEIPT_NOT_FOUND, HttpStatus.NOT_FOUND),

            // ── 5xxx: Lỗi nghiệp vụ / xung đột ──
            Map.entry(ErrorCode.USER_EXISTED,            HttpStatus.CONFLICT),
            Map.entry(ErrorCode.ORIGIN_NAME_DUPLICATED,  HttpStatus.CONFLICT),
            Map.entry(ErrorCode.BRAND_NAME_DUPLICATED,   HttpStatus.CONFLICT),
            Map.entry(ErrorCode.BRAND_SLUG_DUPLICATED,   HttpStatus.CONFLICT),
            Map.entry(ErrorCode.WATCH_TYPE_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.MOVEMENT_TYPE_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.DIAL_SHAPE_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.STYLE_NAME_DUPLICATED,   HttpStatus.CONFLICT),
            Map.entry(ErrorCode.GLASS_MATERIAL_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.STRAP_MATERIAL_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.PRODUCT_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.PRODUCT_VARIANT_SKU_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.PRODUCT_VARIANT_SKU_DUPLICATED_IN_REQUEST, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.CATEGORY_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.CUSTOMER_RANK_NAME_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.CUSTOMER_RANK_THRESHOLD_DUPLICATED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.CATEGORY_IN_USE, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.CUSTOMER_RANK_IN_USE, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.WARRANTY_CLAIM_ALREADY_OPEN, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.INVALID_WARRANTY_STATUS_TRANSITION, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.WARRANTY_EXPIRED, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.INVALID_ORDER_STATUS_TRANSITION, HttpStatus.CONFLICT),
            Map.entry(ErrorCode.INAPPROPRIATE_COMMENT, HttpStatus.BAD_REQUEST),

            // ── Phân hệ User Management ──
            Map.entry(ErrorCode.CANNOT_UPDATE_ADMIN_ROLE, HttpStatus.BAD_REQUEST),
            Map.entry(ErrorCode.BRANCH_NOT_FOUND,        HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.USERNAME_DUPLICATED,     HttpStatus.CONFLICT),
            Map.entry(ErrorCode.EMAIL_DUPLICATED,        HttpStatus.CONFLICT),

            // ── Phân hệ Order Management ──
            Map.entry(ErrorCode.ORDER_NOT_FOUND,          HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.PAYMENT_METHOD_NOT_FOUND, HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.INSUFFICIENT_STOCK,       HttpStatus.CONFLICT),

            // ── Phân hệ Inventory Management ──
            Map.entry(ErrorCode.IMPORT_TICKET_NOT_FOUND,  HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.SUPPLIER_NOT_FOUND,       HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.WAREHOUSE_NOT_FOUND,      HttpStatus.NOT_FOUND),

            // ── Phân hệ Order Fulfillment ──
            Map.entry(ErrorCode.ORDER_NOT_PENDING,         HttpStatus.CONFLICT),
            Map.entry(ErrorCode.SERIAL_NOT_IN_STOCK,       HttpStatus.CONFLICT),
            Map.entry(ErrorCode.FULFILLMENT_MISMATCH,       HttpStatus.CONFLICT),
            Map.entry(ErrorCode.CROSS_BRANCH_FULFILLMENT,   HttpStatus.CONFLICT),

            // ── Phân hệ Giỏ Hàng ──
            Map.entry(ErrorCode.CART_NOT_FOUND,           HttpStatus.NOT_FOUND),
            Map.entry(ErrorCode.CART_DETAIL_NOT_FOUND,     HttpStatus.NOT_FOUND)
     );

    //xử lý các Exception để trả về response phù hợp
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        HttpStatus httpStatus = resolveHttpStatus(errorCode);

        return ResponseEntity
                .status(httpStatus)
                .body(ApiResponse.failure(errorCode.getCode(), ex.getMessage()));
    }

    // ── Xử lý ResourceNotFoundException ──────────────────────────────────────

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleOptimisticLockingFailure(ObjectOptimisticLockingFailureException ex) {
        log.warn("[OPTIMISTIC_LOCKING_FAILURE] Concurrent modification detected: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.failure(
                        ErrorCode.UNCATEGORIZED_EXCEPTION.getCode(),
                        "Dữ liệu vừa được cập nhật bởi một người khác. Vui lòng tải lại trang và thao tác lại!"
                ));
    }

    // Removed specific exception handlers as they are now handled by BusinessException

    // ── Xử lý lỗi validation từ @Valid ───────────────────────────────────────

    /**
     * Xử lý lỗi xác thực dữ liệu đầu vào từ annotation {@code @Valid}.
     * Gộp tất cả thông báo lỗi của các trường lại thành một chuỗi.
     *
     * @param ex ngoại lệ chứa danh sách lỗi validate của từng field
     * @return ResponseEntity HTTP 400 với danh sách lỗi
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationErrors(MethodArgumentNotValidException ex) {
        String errorMessages = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.failure(ErrorCode.INVALID_REQUEST.getCode(), errorMessages));
    }

    // ── Xử lý lỗi kết nối dịch vụ ngoài (Feign Client / Keycloak) ─────────────

    /**
     * Xử lý lỗi ném ra từ Feign Client khi giao tiếp với Keycloak.
     * Ánh xạ các mã lỗi HTTP từ IDP sang mã lỗi nghiệp vụ phù hợp.
     */
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiResponse<Void>> handleFeignException(FeignException ex) {
        log.error("[FeignException] Error from remote identity provider: status={}, message={}, body={}",
                ex.status(), ex.getMessage(), ex.contentUTF8());

        String body = ex.contentUTF8();
        if (body != null && body.contains("invalid_grant")) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure(
                            ErrorCode.UNAUTHENTICATED.getCode(),
                            "Tên tài khoản hoặc mật khẩu không chính xác."
                    ));
        }

        if (ex.status() == 403) {
            // Keycloak báo Forbidden - thường do cấu hình phân quyền Client websitebandongho_id thiếu Service Account roles
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.failure(
                            ErrorCode.UNAUTHORIZED.getCode(),
                            "Lỗi phân quyền hệ thống Keycloak: Client của bạn không có đủ quyền thực hiện hành động này. Vui lòng kiểm tra lại cấu hình Service Account Roles trong Keycloak Admin Console."
                    ));
        }

        if (ex.status() == 409) {
            // Keycloak báo Conflict - thường do Username hoặc Email đã tồn tại trên Keycloak
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ApiResponse.failure(
                            ErrorCode.USER_EXISTED.getCode(),
                            "Tài khoản hoặc email đã tồn tại trên hệ thống Keycloak."
                    ));
        }

        if (ex.status() == 401) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure(
                            ErrorCode.UNAUTHENTICATED.getCode(),
                            "Xác thực client với Keycloak thất bại. Vui lòng kiểm tra lại client-secret trong file cấu hình."
                    ));
        }

        // Lỗi kết nối khác hoặc lỗi 500 từ Keycloak
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure(
                        ErrorCode.UNCATEGORIZED_EXCEPTION.getCode(),
                        "Lỗi kết nối với máy chủ xác thực Keycloak (OIDC)."
                ));
    }

    // ── Xử lý lỗi hệ thống không mong muốn ──────────────────────────────────

    /**
     * Xử lý mọi ngoại lệ không được xử lý bởi các handler chuyên biệt ở trên.
     * Luôn trả về HTTP 500 với mã lỗi {@link ErrorCode#UNCATEGORIZED_EXCEPTION}.
     *
     * @param ex ngoại lệ bất kỳ chưa được xử lý
     * @return ResponseEntity HTTP 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        // ⚠️ LOG FULL STACK TRACE — DO NOT REMOVE. This is the only way to diagnose
        // unexpected exceptions (NPE, DataIntegrityViolation, LockTimeout, etc.)
        // that are otherwise silently swallowed and returned as code:1000.
        log.error("[UNCATEGORIZED_EXCEPTION] Unexpected error caught by GlobalExceptionHandler", ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure(
                        ErrorCode.UNCATEGORIZED_EXCEPTION.getCode(),
                        ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage()
                ));
    }

    // ── Phương thức hỗ trợ nội bộ ────────────────────────────────────────────

    /**
     * Tra bảng ánh xạ để lấy {@link HttpStatus} tương ứng với {@link ErrorCode}.
     * Nếu không tìm thấy ánh xạ (lỗi lập trình – quên thêm vào bảng),
     * fallback về HTTP 400 Bad Request để tránh lộ thông tin hệ thống.
     *
     * @param errorCode mã lỗi cần tra cứu
     * @return HttpStatus tương ứng, hoặc 400 nếu chưa được khai báo trong bảng
     */
    private HttpStatus resolveHttpStatus(ErrorCode errorCode) {
        return ERROR_CODE_HTTP_STATUS_MAP.getOrDefault(errorCode, HttpStatus.BAD_REQUEST);
    }
}
