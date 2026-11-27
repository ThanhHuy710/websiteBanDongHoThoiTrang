package com.stu.edu.vn.Backend.domain.model;

//trạng thái luân chuyển
public enum TransferStatus {
    PENDING,      // Chờ duyệt
    APPROVED,     // Đã duyệt
    IN_TRANSIT,   // Đang luân chuyển
    COMPLETED,    // Đã nhận hàng thành công
    CANCELLED     // Đã huỷ
}
