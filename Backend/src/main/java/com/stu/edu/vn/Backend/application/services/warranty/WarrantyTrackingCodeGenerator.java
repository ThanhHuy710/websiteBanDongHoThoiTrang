package com.stu.edu.vn.Backend.application.services.warranty;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.repository.WarrantyReceiptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

// Sinh mã vận đơn duy nhất cho chiều khách gửi sản phẩm bảo hành.
@Component
@RequiredArgsConstructor
public class WarrantyTrackingCodeGenerator {

    private static final int MAX_GENERATION_ATTEMPTS = 5;
    private static final int RANDOM_PART_LENGTH = 12;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;

    private final WarrantyReceiptRepository receiptRepository;

    // Tạo mã theo ngày và thử lại có giới hạn nếu bị trùng.
    public String generateUniqueCode() {
        String datePart = LocalDate.now().format(DATE_FORMATTER);

        // Kiểm tra trùng trước khi gán mã cho phiếu bảo hành.
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String randomPart = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, RANDOM_PART_LENGTH)
                    .toUpperCase(Locale.ROOT);
            String trackingCode = "BH-" + datePart + "-" + randomPart;
            if (!receiptRepository.existsByOutboundTrackingCode(trackingCode)) {
                return trackingCode;
            }
        }

        throw new BusinessException(ErrorCode.WARRANTY_TRACKING_CODE_GENERATION_FAILED);
    }
}
