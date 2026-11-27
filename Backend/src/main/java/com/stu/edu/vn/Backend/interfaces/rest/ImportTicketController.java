package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.inventory.ImportTicketService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketExcelResponse;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.stu.edu.vn.Backend.domain.common.PageResult;

@Tag(
        name = "Import Tickets",
        description = "Endpoints for creating and managing warehouse import tickets. Responses are wrapped in ApiResponse envelope."
)
@RestController
@RequestMapping("/v1/import-tickets")
@RequiredArgsConstructor
public class ImportTicketController {

    private final ImportTicketService importTicketService;

    @Operation(
            summary = "Create a new warehouse import ticket",
            description = "Creates a new import ticket: calculates total amount server-side, increments variants inventory using pessimistic locks, and generates serials in batch."
    )
    @PostMapping
    public ResponseEntity<ApiResponse<ImportTicketResponse>> createImportTicket(
            @Valid @RequestBody ImportTicketCreateRequest request) {
        ImportTicketResponse response = importTicketService.createImportTicket(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo phiếu nhập kho thành công.", response));
    }

    @Operation(summary = "Lấy danh sách phiếu nhập kho (phân trang)")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<ImportTicketResponse>>> getAllImportTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<ImportTicketResponse> response = importTicketService.getAllImportTickets(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách phiếu nhập kho thành công", response));
    }

    @Operation(summary = "Lấy chi tiết phiếu nhập kho")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ImportTicketResponse>> getImportTicketById(@PathVariable String id) {
        ImportTicketResponse response = importTicketService.getImportTicketById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết phiếu nhập kho thành công", response));
    }

    @Operation(summary = "Đọc file Excel để xem trước danh sách chi tiết phiếu nhập")
    @PostMapping("/preview-excel")
    public ResponseEntity<ApiResponse<ImportTicketExcelResponse>> previewExcel(
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            ImportTicketExcelResponse response =
                    importTicketService.previewExcel(file.getInputStream());
            return ResponseEntity.ok(ApiResponse.success("Đọc file Excel thành công", response));
        } catch (java.io.IOException e) {
            throw new RuntimeException("Lỗi khi đọc file Excel", e);
        }
    }
}
