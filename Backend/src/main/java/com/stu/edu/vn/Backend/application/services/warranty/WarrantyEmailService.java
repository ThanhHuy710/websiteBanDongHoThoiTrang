package com.stu.edu.vn.Backend.application.services.warranty;

import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.infrastructure.integration.sendmail.SendMailClient;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

// Gửi hướng dẫn gửi máy bảo hành sau khi yêu cầu được duyệt.
@Service
@RequiredArgsConstructor
public class WarrantyEmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WarrantyEmailService.class);

    private static final String APPROVAL_TEMPLATE = """
            <!DOCTYPE html>
            <html lang="vi">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Yêu cầu bảo hành đã được duyệt</title>
            </head>
            <body style="margin:0;padding:0;background:#f1f5f9;font-family:'Segoe UI',Arial,sans-serif;color:#0f172a;">
                <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="padding:28px 12px;background:#f1f5f9;">
                    <tr><td align="center">
                        <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="max-width:640px;background:#ffffff;border-radius:18px;overflow:hidden;box-shadow:0 12px 35px rgba(15,23,42,.10);">
                            <tr><td style="padding:30px;background:#0f2747;text-align:center;">
                                <div style="color:#d4af37;font-size:25px;font-weight:800;letter-spacing:3px;">WATCHSTORE</div>
                                <div style="margin-top:7px;color:#dbeafe;font-size:14px;">Trung tâm bảo hành chính hãng</div>
                            </td></tr>
                            <tr><td style="padding:32px;">
                                <p style="margin:0 0 16px;font-size:16px;line-height:1.7;">Kính chào <strong>${customerName}</strong>,</p>
                                <p style="margin:0 0 22px;font-size:15px;line-height:1.8;color:#334155;">
                                    Yêu cầu bảo hành mã <strong style="color:#b8860b;">${receiptId}</strong> của quý khách đã được duyệt.
                                    Quý khách vui lòng đóng gói kỹ đồng hồ, chèn xốp chống sốc và gửi qua bưu điện về địa chỉ Trung tâm bảo hành:
                                </p>
                                <p style="margin:0 0 22px;padding:16px;background:#eff6ff;border:1px solid #bfdbfe;border-radius:10px;text-align:center;color:#1e3a8a;font-size:15px;">
                                    Mã vận đơn gửi bảo hành<br>
                                    <strong style="display:inline-block;margin-top:6px;font-size:20px;letter-spacing:1px;color:#0f2747;">${outboundTrackingCode}</strong>
                                </p>
                                <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background:#f8fafc;border:1px solid #e2e8f0;border-left:4px solid #d4af37;border-radius:10px;">
                                    <tr><td style="padding:20px;font-size:14px;line-height:1.9;color:#334155;">
                                        <strong style="font-size:16px;color:#0f2747;">${branchName}</strong><br>
                                        <strong>Địa chỉ:</strong> ${branchAddress}<br>
                                        <strong>Người nhận:</strong> Bộ phận Bảo hành<br>
                                        <strong>Số điện thoại:</strong> ${branchPhone}
                                    </td></tr>
                                </table>
                                <p style="margin:22px 0 0;padding:14px 16px;background:#fffbeb;border-radius:10px;color:#92400e;font-size:14px;line-height:1.7;">
                                    Vui lòng ghi chú mã phiếu <strong>${receiptId}</strong> bên ngoài hộp để chúng tôi tiếp nhận nhanh chóng.
                                </p>
                            </td></tr>
                            <tr><td style="padding:20px 28px;background:#0f172a;text-align:center;color:#94a3b8;font-size:12px;">
                                © 2026 WatchStore. Email này được gửi tự động từ hệ thống bảo hành.
                            </td></tr>
                        </table>
                    </td></tr>
                </table>
            </body>
            </html>
            """;

    private final SendMailClient sendMailClient;

    // Gửi email duyệt bảo hành kèm địa chỉ chi nhánh tiếp nhận.
    @Async
    public void sendWarrantyApprovalEmail(
            String customerName,
            String customerEmail,
            String receiptId,
            String outboundTrackingCode,
            Branch branch) {
        if (customerEmail == null || customerEmail.isBlank()) {
            LOGGER.warn("Cannot send approval email for warranty receipt {} because customer email is missing", receiptId);
            return;
        }
        if (branch == null) {
            LOGGER.warn("Cannot send approval email for warranty receipt {} because branch is missing", receiptId);
            return;
        }

        // Gửi email bất đồng bộ để không giữ transaction cập nhật phiếu.
        try {
            String html = APPROVAL_TEMPLATE
                    .replace("${customerName}", html(customerName, "Quý khách"))
                    .replace("${receiptId}", html(receiptId, ""))
                    .replace("${outboundTrackingCode}", html(outboundTrackingCode, "Chưa cập nhật"))
                    .replace("${branchName}", html(branch.getName(), "Chi nhánh WatchStore"))
                    .replace("${branchAddress}", html(branch.getDetailedAddress(), "Đang cập nhật"))
                    .replace("${branchPhone}", html(branch.getPhoneNumber(), "Đang cập nhật"));

            sendMailClient.sendHtmlEmail(
                    customerEmail.trim(),
                    "Yêu cầu bảo hành #" + receiptId + " đã được duyệt",
                    html
            );
            LOGGER.info("Sent approval email for warranty receipt {} to {}", receiptId, customerEmail);
        // Chỉ ghi log khi email lỗi để không làm mất trạng thái đã duyệt.
        } catch (Exception exception) {
            LOGGER.error("Failed to send approval email for warranty receipt {} to {}", receiptId, customerEmail, exception);
        }
    }

    // Escape nội dung động trước khi chèn vào email HTML.
    private String html(String value, String fallback) {
        String safeValue = value == null || value.isBlank() ? fallback : value.trim();
        return safeValue
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
