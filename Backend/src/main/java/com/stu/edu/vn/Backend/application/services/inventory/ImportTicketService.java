package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.model.ImportTicket;
import com.stu.edu.vn.Backend.domain.model.ImportTicketDetail;
import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.repository.ImportTicketRepository;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportDetailRequest;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.ImportTicketMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.io.InputStream;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketExcelResponse;
import com.stu.edu.vn.Backend.interfaces.dto.importticket.ImportTicketExcelResponse.ExcelDetail;

// Xử lý nhập hàng, tăng tồn kho và sinh serial vật lý theo từng sản phẩm.
@Service
@RequiredArgsConstructor
public class ImportTicketService {

    private final ImportTicketRepository importTicketRepository;
    private final InventorySerialRepository inventorySerialRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    private final ImportTicketMapper importTicketMapper;


    // Tạo phiếu nhập, cập nhật tồn kho và sinh serial trong một transaction.
    @Transactional
    public ImportTicketResponse createImportTicket(ImportTicketCreateRequest request) {
        // Bước 1: Xác thực người lập phiếu nhập tồn tại.
        User admin = userRepository.findById(request.getAdminId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));

        // Bước 2: Khởi tạo phiếu nhập với thời gian hiện tại.
        ImportTicket importTicket = importTicketMapper.requestToDomain(request);
        importTicket.setImportDate(LocalDateTime.now());

        // Bước 3: Tính tổng tiền phía server và tạo chi tiết phiếu.
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<ImportTicketDetail> details = new ArrayList<>();

        // Tính thành tiền của từng biến thể nhập kho.
        for (ImportDetailRequest detailRequest : request.getDetails()) {
            ImportTicketDetail detail = importTicketMapper.requestToDomain(detailRequest);
            detail.setTicket(importTicket);
            
            // Thành tiền được tính từ đơn giá và số lượng thực nhập.
            BigDecimal lineAmount = detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getQuantity()));
            totalAmount = totalAmount.add(lineAmount);
            
            details.add(detail);
        }

        importTicket.setTotalAmount(totalAmount);
        importTicket.setDetails(details);

        // Bước 4: Lưu phiếu nhập cùng danh sách chi tiết.
        ImportTicket savedTicket = importTicketRepository.save(importTicket);

        // Bước 5: Chuẩn bị tăng tồn kho và sinh serial vật lý.
        List<InventorySerial> serialsToInsert = new ArrayList<>();

        // Xử lý tồn kho cho từng dòng chi tiết đã lưu.
        for (ImportTicketDetail detail : savedTicket.getDetails()) {
            // Nạp biến thể để cập nhật bằng optimistic locking.
            ProductVariant variant = productVariantRepository.findById(detail.getVariantId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));

            // Cộng số lượng thực nhập vào tồn kho bán được.
            variant.setQuantity(variant.getQuantity() + detail.getQuantity());
            try {
                productVariantRepository.save(variant);
            // Chuyển xung đột cập nhật kho thành lỗi nghiệp vụ dễ hiểu.
            } catch (ObjectOptimisticLockingFailureException e) {
                throw new BusinessException(
                        ErrorCode.INSUFFICIENT_STOCK,
                        "Sản phẩm vừa được cập nhật bởi người khác, vui lòng thử lại."
                );
            }

            // Sinh một serial vật lý cho mỗi đơn vị được nhập.
            for (int i = 0; i < detail.getQuantity(); i++) {
                InventorySerial serial = new InventorySerial();
                serial.setVariant(variant);
                serial.setWarehouse(savedTicket.getReceivingWarehouse());
                serial.setImportTicket(savedTicket);
                
                // Ghép SKU với UUID rút gọn để tạo mã serial dễ tra cứu.
                String uuidPart = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
                String serialCode = String.format("SN-%s-%s", variant.getSku(), uuidPart);
                serial.setSerialNumber(serialCode);
                
                serial.setLifeCycleStatus(InventorySerialStatus.IN_STOCK);
                
                serialsToInsert.add(serial);
            }
        }

        // Bước 6: Lưu hàng loạt serial sau khi xử lý toàn bộ chi tiết.
        if (!serialsToInsert.isEmpty()) {
            inventorySerialRepository.saveAll(serialsToInsert);
        }

        // Trả phiếu nhập đã hoàn tất về client.
        return importTicketMapper.domainToResponse(savedTicket);
    }


    // Lấy danh sách phiếu nhập theo phân trang.
    @Transactional(readOnly = true)
    public PageResult<ImportTicketResponse> getAllImportTickets(int page, int size) {
        PageResult<ImportTicket> pageResult = importTicketRepository.findAll(page, size);
        return new PageResult<>(
                pageResult.getData().stream()
                        .map(importTicketMapper::domainToResponse)
                        .toList(),
                pageResult.getCurrentPage(),
                pageResult.getTotalPages(),
                pageResult.getTotalElements()
        );
    }


    // Lấy chi tiết phiếu nhập theo mã.
    @Transactional(readOnly = true)
    public ImportTicketResponse getImportTicketById(String id) {
        ImportTicket ticket = importTicketRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.IMPORT_TICKET_NOT_FOUND));
        return importTicketMapper.domainToResponse(ticket);
    }

    // Đọc trước file Excel và phân loại dòng hợp lệ hoặc lỗi.
    @Transactional(readOnly = true)
    public ImportTicketExcelResponse previewExcel(InputStream inputStream) {
        ImportTicketExcelResponse response = new ImportTicketExcelResponse();

        // Mở workbook và gom lỗi theo từng dòng thay vì dừng toàn bộ file.
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);

            // Duyệt dữ liệu từ dòng thứ hai sau tiêu đề.
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // Đọc và kiểm tra độc lập từng dòng nhập hàng.
                try {
                    // Đọc cột SKU (Cột 0)
                    String sku = "";
                    if (row.getCell(0) != null) {
                        sku = row.getCell(0).getStringCellValue().trim();
                    }

                    // Đọc cột Số lượng (Cột 1)
                    int quantity = 0;
                    if (row.getCell(1) != null) {
                        quantity = (int) row.getCell(1).getNumericCellValue();
                    }

                    // Đọc cột Đơn giá (Cột 2)
                    double unitPrice = 0.0;
                    if (row.getCell(2) != null) {
                        unitPrice = row.getCell(2).getNumericCellValue();
                    }

                    if (sku.isEmpty()) {
                        continue;
                    }

                    if (quantity <= 0) {
                        response.getErrors().add("Dòng " + (i + 1) + ": Số lượng phải lớn hơn 0");
                        continue;
                    }

                    if (unitPrice <= 0) {
                        response.getErrors().add("Dòng " + (i + 1) + ": Đơn giá phải lớn hơn 0");
                        continue;
                    }

                    // Đối chiếu SKU với biến thể đang tồn tại.
                    java.util.Optional<ProductVariant> variantOpt = productVariantRepository.findBySku(sku);
                    
                    if (variantOpt.isEmpty()) {
                        response.getErrors().add("Dòng " + (i + 1) + ": Không tìm thấy mã SKU '" + sku + "'");
                    } else {
                        ProductVariant variant = variantOpt.get();
                        ExcelDetail detail = ExcelDetail.builder()
                                .sku(sku)
                                .productId(variant.getProductId())
                                .variantId(variant.getId())
                                .quantity(quantity)
                                .unitPrice(unitPrice)
                                .build();
                        response.getValidDetails().add(detail);
                    }
                // Ghi lỗi dòng hiện tại và tiếp tục đọc các dòng sau.
                } catch (Exception ex) {
                    response.getErrors().add("Dòng " + (i + 1) + ": Dữ liệu không hợp lệ (" + ex.getMessage() + ")");
                }
            }
        // Báo lỗi cấp file khi workbook không thể đọc.
        } catch (Exception e) {
            response.getErrors().add("Lỗi khi đọc file Excel: " + e.getMessage());
        }

        return response;
    }
}
