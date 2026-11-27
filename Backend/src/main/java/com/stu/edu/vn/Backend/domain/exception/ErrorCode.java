package com.stu.edu.vn.Backend.domain.exception;

//mã lỗi của hệ thống
public enum ErrorCode {

    CATEGORY_NOT_FOUND(4024, "Danh mục sản phẩm không tồn tại trong hệ thống."),

    CUSTOMER_RANK_NOT_FOUND(4025, "Hạng khách hàng không tồn tại trong hệ thống."),

    WARRANTY_RECEIPT_NOT_FOUND(4026, "Yêu cầu bảo hành không tồn tại trong hệ thống."),

    CATEGORY_NAME_DUPLICATED(5025, "Tên danh mục đã tồn tại trong hệ thống."),

    CUSTOMER_RANK_NAME_DUPLICATED(5026, "Tên hạng khách hàng đã tồn tại trong hệ thống."),

    CUSTOMER_RANK_THRESHOLD_DUPLICATED(5027, "Mức chi tiêu tối thiểu đã được sử dụng bởi hạng khác."),

    CATEGORY_IN_USE(5028, "Danh mục đang được sử dụng và không thể xóa."),

    CUSTOMER_RANK_IN_USE(5029, "Hạng khách hàng đang được sử dụng và không thể xóa."),

    WARRANTY_CLAIM_ALREADY_OPEN(5030, "Bảo hành này đang có một yêu cầu chưa hoàn tất."),

    INVALID_WARRANTY_STATUS_TRANSITION(5031, "Chuyển trạng thái bảo hành không hợp lệ."),

    WARRANTY_EXPIRED(5032, "Bảo hành điện tử đã hết hạn."),

    INVALID_ORDER_STATUS_TRANSITION(5034, "Chuyển trạng thái đơn hàng không hợp lệ."),

    WARRANTY_TRACKING_CODE_GENERATION_FAILED(5035, "Không thể tạo mã vận đơn bảo hành duy nhất."),

    //1xxx:chưa xác định đc lỗi
    UNCATEGORIZED_EXCEPTION(1000, "Đã xảy ra lỗi không xác định. Vui lòng thử lại sau."),

    IDENTITY_PROVIDER_ERROR(1001, "Hệ thống xác thực đang tạm thời không khả dụng."),

    EMAIL_DELIVERY_FAILED(1002, "Không thể gửi email. Vui lòng thử lại sau."),

    //2xxx: Lỗi xác thực dữ liệu đầu vào
    INVALID_KEY(2000, "Tham số yêu cầu không hợp lệ."),

    INVALID_REQUEST(2001, "Dữ liệu đầu vào không hợp lệ."),
    
    VALIDATION_ERROR(2002, "Lỗi kiểm tra tính hợp lệ dữ liệu."),

    //3xxx:lỗi phân quyền
    UNAUTHENTICATED(3000, "Bạn chưa đăng nhập. Vui lòng đăng nhập để tiếp tục."),

    UNAUTHORIZED(3001, "Bạn không có quyền thực hiện thao tác này."),

    INVALID_CREDENTIALS(3002, "Thông tin đăng nhập không chính xác."),

    // ── 4xxx: Lỗi tài nguyên không tồn tại
    USER_NOT_EXISTED(4000, "Người dùng không tồn tại trong hệ thống."),

    ORIGIN_NOT_FOUND(4001, "Xuất xứ không tồn tại trong hệ thống."),

    BRAND_NOT_FOUND(4002, "Thương hiệu không tồn tại trong hệ thống."),

    WATCH_TYPE_NOT_FOUND(4003, "Phân loại đồng hồ không tồn tại trong hệ thống."),

    MOVEMENT_TYPE_NOT_FOUND(4004, "Loại bộ máy không tồn tại trong hệ thống."),

    DIAL_SHAPE_NOT_FOUND(4005, "Kiểu dáng mặt đồng hồ không tồn tại trong hệ thống."),

    STYLE_NOT_FOUND(4006, "Phong cách thiết kế không tồn tại trong hệ thống."),

    GLASS_MATERIAL_NOT_FOUND(4007, "Chất liệu mặt kính không tồn tại trong hệ thống."),

    STRAP_MATERIAL_NOT_FOUND(4008, "Chất liệu dây đeo không tồn tại trong hệ thống."),

    //5xxx: Lỗi nghiệp vụ / xung đột dữ liệu
    USER_EXISTED(5000, "Người dùng đã tồn tại trong hệ thống."),

    ORIGIN_NAME_DUPLICATED(5001, "Tên quốc gia xuất xứ đã tồn tại trong hệ thống."),

    BRAND_NAME_DUPLICATED(5002, "Tên thương hiệu đã tồn tại trong hệ thống."),

    BRAND_SLUG_DUPLICATED(5003, "Đường dẫn SEO (Slug) của thương hiệu đã tồn tại trong hệ thống."),

    WATCH_TYPE_NAME_DUPLICATED(5004, "Tên phân loại đồng hồ đã tồn tại trong hệ thống."),

    MOVEMENT_TYPE_NAME_DUPLICATED(5005, "Tên loại bộ máy đã tồn tại trong hệ thống."),

    DIAL_SHAPE_NAME_DUPLICATED(5006, "Tên kiểu dáng mặt đồng hồ đã tồn tại trong hệ thống."),

    STYLE_NAME_DUPLICATED(5007, "Tên phong cách thiết kế đã tồn tại trong hệ thống."),

    GLASS_MATERIAL_NAME_DUPLICATED(5008, "Tên chất liệu mặt kính đã tồn tại trong hệ thống."),

    STRAP_MATERIAL_NAME_DUPLICATED(5009, "Tên chất liệu dây đeo đã tồn tại trong hệ thống."),

    PRODUCT_NOT_FOUND(4009, "Sản phẩm không tồn tại trong hệ thống."),

    PRODUCT_VARIANT_NOT_FOUND(4010, "Biến thể sản phẩm không tồn tại trong hệ thống."),

    PRODUCT_NAME_DUPLICATED(5010, "Tên sản phẩm đã tồn tại trong hệ thống."),

    PRODUCT_VARIANT_SKU_DUPLICATED(5011, "Mã SKU của biến thể sản phẩm đã tồn tại trong hệ thống."),

    PRODUCT_VARIANT_SKU_DUPLICATED_IN_REQUEST(5012, "Danh sách biến thể trong yêu cầu chứa mã SKU bị trùng lặp."),

    BRANCH_NOT_FOUND(4011, "Chi nhánh không tồn tại trong hệ thống."),

    USERNAME_DUPLICATED(5013, "Tên tài khoản (username) đã tồn tại trong hệ thống."),

    EMAIL_DUPLICATED(5014, "Địa chỉ email đã tồn tại trong hệ thống."),

    ORDER_NOT_FOUND(4012, "Đơn hàng không tồn tại trong hệ thống."),

    PAYMENT_METHOD_NOT_FOUND(4013, "Phương thức thanh toán không tồn tại trong hệ thống."),

    IMPORT_TICKET_NOT_FOUND(4014, "Phiếu nhập hàng không tồn tại trong hệ thống."),

    SUPPLIER_NOT_FOUND(4015, "Nhà cung cấp không tồn tại trong hệ thống."),

    WAREHOUSE_NOT_FOUND(4016, "Kho hàng không tồn tại trong hệ thống."),

    CART_NOT_FOUND(4017, "Giỏ hàng không tồn tại trong hệ thống."),

    CART_DETAIL_NOT_FOUND(4018, "Chi tiết giỏ hàng không tồn tại."),

    INSUFFICIENT_STOCK(5015, "Số lượng sản phẩm trong kho không đủ để thực hiện giao dịch."),

    ORDER_NOT_PENDING(5016, "Đơn hàng phải ở trạng thái PENDING hoặc PAID để duyệt xuất kho."),

    SERIAL_NOT_IN_STOCK(5017, "Số Serial sản phẩm không tồn tại hoặc không ở trạng thái TRONG KHO (IN_STOCK)."),

    FULFILLMENT_MISMATCH(5018, "Danh sách mã Serial không khớp với chi tiết sản phẩm và số lượng của đơn hàng."),

    CROSS_BRANCH_FULFILLMENT(5019, "Xuất kho chéo chi nhánh không hợp lệ. Số Serial không thuộc kho của chi nhánh thực hiện."),

    GHN_INTEGRATION_ERROR(5020, "Lỗi kết nối hoặc xử lý từ đối tác vận chuyển GHN."),

    CANNOT_UPDATE_ADMIN_ROLE(5021, "Không thể thay đổi vai trò của tài khoản Quản trị viên (ADMIN)."),

    DISCOUNT_NOT_FOUND(4019, "Mã giảm giá không tồn tại trong hệ thống."),

    DISCOUNT_CODE_DUPLICATED(5022, "Mã giảm giá đã tồn tại trong hệ thống."),

    DISCOUNT_INVALID(5023, "Mã giảm giá không hợp lệ hoặc đã hết hạn."),

    DISCOUNT_TYPE_NOT_FOUND(4020, "Loại mã giảm giá không tồn tại trong hệ thống."),

    ELECTRONIC_WARRANTY_NOT_FOUND(4021, "Thẻ bảo hành điện tử không tồn tại trong hệ thống."),

    INVENTORY_SERIAL_NOT_FOUND(4022, "Số Serial không tồn tại trong hệ thống."),

    ELECTRONIC_WARRANTY_SERIAL_DUPLICATED(5024, "Số Serial này đã được kích hoạt bảo hành điện tử."),

    INAPPROPRIATE_COMMENT(5033, "Bình luận chứa từ ngữ không phù hợp."),

    BLOG_NOT_FOUND(4023,"Không tìm thấy bài báo " );

    //Mã lỗi
    private final int code;

    //Thông điệp lỗi trả về
    private final String message;


    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }


    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
