package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.interfaces.dto.transferticket.CreateTransferTicketRequest;
import com.stu.edu.vn.Backend.interfaces.dto.transferticket.BranchStockDTO;
import com.stu.edu.vn.Backend.application.services.inventory.TransferTicketService;
import com.stu.edu.vn.Backend.application.services.auth.UserService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.transferticket.TransferTicketResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserDetailResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Inventory Transfers", description = "Quản lý phiếu luân chuyển kho giữa các chi nhánh")
@RestController
@RequestMapping("/v1/transfers")
@RequiredArgsConstructor
public class TransferTicketController {

    private final TransferTicketService transferService;
    private final UserService userService;

    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private UserDetailResponse getCurrentUser() {
        String userId = getCurrentUserId();
        return userService.getUserById(userId);
    }

    private String getBranchId(UserDetailResponse user) {
        return user.getBranch() != null ? user.getBranch().getId() : null;
    }

    @Operation(summary = "Kiểm tra tồn kho theo mã SKU")
    @GetMapping("/check-stock")
    public ResponseEntity<ApiResponse<List<BranchStockDTO>>> checkStockBySku(
            @RequestParam String sku) {
        UserDetailResponse currentUser = getCurrentUser();
        String currentBranchId = getBranchId(currentUser);
        
        List<BranchStockDTO> result = transferService.checkStockBySku(sku, currentBranchId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin tồn kho thành công", result));
    }

    @Operation(summary = "Tạo phiếu luân chuyển (Xin hàng)")
    @PostMapping
    public ResponseEntity<ApiResponse<TransferTicketResponse>> createTransfer(
            @Valid @RequestBody CreateTransferTicketRequest request) {
        UserDetailResponse currentUser = getCurrentUser();
        String destinationWarehouseId = getBranchId(currentUser);

        if (destinationWarehouseId == null || destinationWarehouseId.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Người dùng chưa được phân công chi nhánh. Không thể tạo phiếu luân chuyển.");
        }

        TransferTicketResponse transfer = transferService.createTransfer(request, destinationWarehouseId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Tạo phiếu luân chuyển thành công", transfer));
    }

    @Operation(summary = "Duyệt phiếu xin hàng")
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approveTransfer(
            @PathVariable String id) {
        UserDetailResponse currentUser = getCurrentUser();
        String approvedByBranchId = getBranchId(currentUser);
        boolean isAdmin = isAdmin(currentUser);

        if (!isAdmin && (approvedByBranchId == null || approvedByBranchId.isEmpty())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Người dùng chưa được phân công chi nhánh. Không thể duyệt phiếu.");
        }

        transferService.approveTransfer(id, approvedByBranchId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Duyệt phiếu xin hàng thành công"));
    }

    @Operation(summary = "Xác nhận chuyển hàng đi")
    @PutMapping("/{id}/ship")
    public ResponseEntity<ApiResponse<Void>> shipTransfer(
            @PathVariable String id) {
        UserDetailResponse currentUser = getCurrentUser();
        String shippedByBranchId = getBranchId(currentUser);
        boolean isAdmin = isAdmin(currentUser);

        if (!isAdmin && (shippedByBranchId == null || shippedByBranchId.isEmpty())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Người dùng chưa được phân công chi nhánh. Không thể chuyển trạng thái.");
        }

        transferService.shipTransfer(id, shippedByBranchId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Chuyển trạng thái đang vận chuyển thành công"));
    }

    @Operation(summary = "Hủy phiếu luân chuyển chưa xuất hàng")
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelTransfer(@PathVariable String id) {
        UserDetailResponse currentUser = getCurrentUser();
        String actorBranchId = getBranchId(currentUser);
        boolean isAdmin = isAdmin(currentUser);

        // Nhân viên bắt buộc phải thuộc một chi nhánh để hủy phiếu liên quan.
        if (!isAdmin && (actorBranchId == null || actorBranchId.isEmpty())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Người dùng chưa được phân công chi nhánh. Không thể hủy phiếu.");
        }

        transferService.cancelTransfer(id, actorBranchId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Hủy phiếu luân chuyển thành công"));
    }

    @Operation(summary = "Xác nhận nhận hàng cho phiếu luân chuyển")
    @PutMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmTransfer(
            @PathVariable String id) {
        UserDetailResponse currentUser = getCurrentUser();
        String confirmedByBranchId = getBranchId(currentUser);
        boolean isAdmin = isAdmin(currentUser);

        if (!isAdmin && (confirmedByBranchId == null || confirmedByBranchId.isEmpty())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Người dùng chưa được phân công chi nhánh. Không thể xác nhận.");
        }

        transferService.confirmTransfer(id, confirmedByBranchId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Xác nhận nhận hàng thành công"));
    }

    @Operation(summary = "Tìm kiếm phiếu luân chuyển nâng cao")
    @PostMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<TransferTicketResponse>>> searchTransfers(
            @RequestBody com.stu.edu.vn.Backend.interfaces.dto.transferticket.TransferTicketSearchRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        UserDetailResponse currentUser = getCurrentUser();
        String warehouseId = null;
        
        // Nếu không phải ADMIN thì chỉ xem phiếu của chi nhánh mình
        if (!isAdmin(currentUser)) {
            warehouseId = getBranchId(currentUser);
        }

        PageResult<TransferTicketResponse> result = transferService.searchTransfers(warehouseId, request, page, size);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm phiếu luân chuyển thành công", result));
    }

    @Operation(summary = "Lấy danh sách phiếu luân chuyển")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<TransferTicketResponse>>> getTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        UserDetailResponse currentUser = getCurrentUser();
        String warehouseId = null;
        
        // Nếu không phải ADMIN thì chỉ xem phiếu của chi nhánh mình
        if (!isAdmin(currentUser)) {
            warehouseId = getBranchId(currentUser);
        }

        PageResult<TransferTicketResponse> result = transferService.getTransfers(warehouseId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách phiếu luân chuyển thành công", result));
    }

    @Operation(summary = "Lấy danh sách Serial khả dụng của một biến thể tại một chi nhánh")
    @GetMapping("/serials")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableSerials(
            @RequestParam String sku,
            @RequestParam String warehouseId) { // NOTE: frontend actually sends branchId here
            
        List<String> serialNumbers = transferService.getAvailableSerials(sku, warehouseId);
                
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách Serial thành công", serialNumbers));
    }

    // Chuẩn hóa vai trò trả về từ hồ sơ nội bộ để kiểm tra quyền quản trị.
    private boolean isAdmin(UserDetailResponse user) {
        return "ADMIN".equalsIgnoreCase(user.getRole());
    }
}
