package com.stu.edu.vn.Backend.application.services.order;

import com.stu.edu.vn.Backend.infrastructure.integration.sendmail.SendMailClient;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.order.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

// Gửi email xác nhận đặt hàng và thông báo đơn đã vận chuyển.
@Service
@RequiredArgsConstructor
public class OrderEmailService {

    private final SendMailClient sendMailClient;
    private static final Logger logger = LoggerFactory.getLogger(OrderEmailService.class);

    private static final String HTML_TEMPLATE = "<!DOCTYPE html>\n" +
            "<html lang=\"vi\">\n" +
            "<head>\n" +
            "    <meta charset=\"UTF-8\">\n" +
            "    <title>Xác nhận đơn hàng thành công</title>\n" +
            "</head>\n" +
            "<body style=\"margin: 0; padding: 0; font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f6f8; color: #333333;\">\n" +
            "    <table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color: #f4f6f8; padding: 20px 0;\">\n" +
            "        <tr>\n" +
            "            <td align=\"center\">\n" +
            "                <table width=\"600\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 10px rgba(0,0,0,0.05);\">\n" +
            "                    \n" +
            "                    <tr>\n" +
            "                        <td align=\"center\" style=\"background-color: #0f172a; padding: 30px 20px;\">\n" +
            "                            <h1 style=\"color: #f59e0b; margin: 0; font-size: 24px; text-transform: uppercase; letter-spacing: 2px;\">WATCHSTORE</h1>\n" +
            "                            <p style=\"color: #94a3b8; margin: 5px 0 0 0; font-size: 14px;\">Cảm ơn bạn đã đặt hàng tại hệ thống của chúng tôi</p>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 30px 30px 15px 30px;\">\n" +
            "                            <p style=\"margin: 0; font-size: 16px; line-height: 1.6;\">Chào <strong>${customerName}</strong>,</p>\n" +
            "                            <p style=\"margin: 10px 0 0 0; font-size: 14px; line-height: 1.6; color: #555555;\">\n" +
            "                                Đơn hàng của bạn đã được tiếp nhận thành công và đang chờ nhân viên kiểm tra kho luân chuyển. Dưới đây là thông tin chi tiết về đơn hàng của bạn:\n" +
            "                            </p>\n" +
            "                            <table width=\"100%\" style=\"margin-top: 15px; background-color: #f8fafc; border-radius: 6px; padding: 12px;\">\n" +
            "                                <tr>\n" +
            "                                    <td style=\"font-size: 13px; color: #64748b;\">Mã đơn hàng: <span style=\"color: #0f172a; font-weight: bold;\">#${orderId}</span></td>\n" +
            "                                    <td align=\"right\" style=\"font-size: 13px; color: #64748b;\">Ngày đặt: <span style=\"color: #0f172a; font-weight: bold;\">${orderDate}</span></td>\n" +
            "                                </tr>\n" +
            "                            </table>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 0 30px 15px 30px;\">\n" +
            "                            <h3 style=\"margin: 0 0 10px 0; font-size: 14px; text-transform: uppercase; color: #0f172a; border-bottom: 2px solid #e2e8f0; padding-bottom: 5px;\">Thông tin giao hàng</h3>\n" +
            "                            <table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"font-size: 13px; line-height: 1.8; color: #475569;\">\n" +
            "                                <tr>\n" +
            "                                    <td width=\"30%\"><strong>Người nhận:</strong></td>\n" +
            "                                    <td>${receiverName}</td>\n" +
            "                                </tr>\n" +
            "                                <tr>\n" +
            "                                    <td><strong>Số điện thoại:</strong></td>\n" +
            "                                    <td>${receiverPhone}</td>\n" +
            "                                </tr>\n" +
            "                                <tr>\n" +
            "                                    <td><strong>Địa chỉ nhận:</strong></td>\n" +
            "                                    <td>${shippingAddress}</td>\n" +
            "                                </tr>\n" +
            "                                <tr>\n" +
            "                                    <td><strong>Thanh toán:</strong></td>\n" +
            "                                    <td><span style=\"background-color: #e2e8f0; padding: 2px 6px; border-radius: 4px; font-weight: bold; font-size: 11px; color: #0f172a;\">${paymentMethod}</span></td>\n" +
            "                                </tr>\n" +
            "                            </table>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 0 30px 15px 30px;\">\n" +
            "                            <h3 style=\"margin: 0 0 10px 0; font-size: 14px; text-transform: uppercase; color: #0f172a; border-bottom: 2px solid #e2e8f0; padding-bottom: 5px;\">Chi tiết sản phẩm</h3>\n" +
            "                            <table width=\"100%\" cellpadding=\"10\" cellspacing=\"0\" style=\"font-size: 13px; border-collapse: collapse;\">\n" +
            "                                <thead>\n" +
            "                                    <tr style=\"background-color: #f1f5f9;\">\n" +
            "                                        <th align=\"left\" style=\"border-bottom: 1px solid #cbd5e1; color: #334155;\">Sản phẩm</th>\n" +
            "                                        <th align=\"center\" style=\"border-bottom: 1px solid #cbd5e1; color: #334155; width: 15%;\">SL</th>\n" +
            "                                        <th align=\"right\" style=\"border-bottom: 1px solid #cbd5e1; color: #334155; width: 25%;\">Thành tiền</th>\n" +
            "                                    </tr>\n" +
            "                                </thead>\n" +
            "                                <tbody>\n" +
            "                                    ${productsList}\n" +
            "                                </tbody>\n" +
            "                            </table>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 0 30px 30px 30px;\">\n" +
            "                            <table width=\"60%\" align=\"right\" cellpadding=\"5\" cellspacing=\"0\" style=\"font-size: 13px; color: #475569;\">\n" +
            "                                <tr>\n" +
            "                                    <td align=\"left\">Tổng tiền hàng:</td>\n" +
            "                                    <td align=\"right\" style=\"color: #0f172a;\">${totalItemPrice} đ</td>\n" +
            "                                </tr>\n" +
            "                                <tr>\n" +
            "                                    <td align=\"left\">Phí vận chuyển:</td>\n" +
            "                                    <td align=\"right\" style=\"color: #0f172a;\">+ ${shippingFee} đ</td>\n" +
            "                                </tr>\n" +
            "                                <tr>\n" +
            "                                    <td align=\"left\" style=\"color: #dc2626;\">Giảm giá Voucher:</td>\n" +
            "                                    <td align=\"right\" style=\"color: #dc2626;\">- ${discountAmount} đ</td>\n" +
            "                                </tr>\n" +
            "                                <tr style=\"font-size: 16px; font-weight: bold;\">\n" +
            "                                    <td align=\"left\" style=\"color: #0f172a; border-top: 1px solid #cbd5e1; padding-top: 10px;\">Tổng thanh toán:</td>\n" +
            "                                    <td align=\"right\" style=\"color: #f59e0b; border-top: 1px solid #cbd5e1; padding-top: 10px;\">${finalAmount} đ</td>\n" +
            "                                </tr>\n" +
            "                            </table>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"background-color: #f8fafc; padding: 20px; text-align: center; font-size: 12px; color: #94a3b8; border-top: 1px solid #e2e8f0;\">\n" +
            "                            <p style=\"margin: 0 0 5px 0;\">Mọi thắc mắc vui lòng liên hệ hotline: <strong>0123456789</strong></p>\n" +
            "                            <p style=\"margin: 0;\">© 2026 WatchStore. All rights reserved.</p>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                </table>\n" +
            "            </td>\n" +
            "        </tr>\n" +
            "    </table>\n" +
            "</body>\n" +
            "</html>";

    private static final String SHIPPED_HTML_TEMPLATE = "<!DOCTYPE html>\n" +
            "<html lang=\"vi\">\n" +
            "<head>\n" +
            "    <meta charset=\"UTF-8\">\n" +
            "    <title>Đơn hàng đang được giao</title>\n" +
            "</head>\n" +
            "<body style=\"margin: 0; padding: 0; font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f6f8; color: #333333;\">\n" +
            "    <table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color: #f4f6f8; padding: 20px 0;\">\n" +
            "        <tr>\n" +
            "            <td align=\"center\">\n" +
            "                <table width=\"600\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 10px rgba(0,0,0,0.05);\">\n" +
            "                    \n" +
            "                    <tr>\n" +
            "                        <td align=\"center\" style=\"background-color: #0f172a; padding: 30px 20px;\">\n" +
            "                            <h1 style=\"color: #f59e0b; margin: 0; font-size: 24px; text-transform: uppercase; letter-spacing: 2px;\">WATCHSTORE</h1>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 30px 30px 20px 30px; text-align: center;\">\n" +
            "                            <h2 style=\"margin: 0 0 15px 0; color: #0f172a; font-size: 20px;\">Đơn hàng #${orderId} đang trên đường giao!</h2>\n" +
            "                            <p style=\"margin: 0; font-size: 15px; line-height: 1.6;\">Chào <strong>${customerName}</strong>,</p>\n" +
            "                            <p style=\"margin: 10px 0 20px 0; font-size: 15px; line-height: 1.6; color: #555555;\">\n" +
            "                                Đơn hàng của bạn đã được đóng gói cẩn thận và đang được giao đến bạn bởi đơn vị vận chuyển <strong>${shippingProvider}</strong>.\n" +
            "                            </p>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 0 30px 10px 30px;\">\n" +
            "                            <hr style=\"border: none; border-top: 1px solid #e2e8f0; margin: 0;\">\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 10px 30px 20px 30px;\">\n" +
            "                            <h3 style=\"margin: 0 0 15px 0; font-size: 16px; color: #0f172a;\">Thông tin đơn hàng</h3>\n" +
            "                            \n" +
            "                            <table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin-bottom: 10px;\">\n" +
            "                                ${productsList}\n" +
            "                            </table>\n" +
            "                            </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"padding: 0 30px 30px 30px;\">\n" +
            "                            <table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\">\n" +
            "                                <tr>\n" +
            "                                    <td width=\"50%\" valign=\"top\" style=\"padding-right: 10px;\">\n" +
            "                                        <h3 style=\"margin: 0 0 10px 0; font-size: 14px; text-transform: uppercase; color: #64748b;\">Địa chỉ giao hàng</h3>\n" +
            "                                        <p style=\"margin: 0; font-size: 13px; line-height: 1.6; color: #0f172a;\">\n" +
            "                                            <strong>${receiverName}</strong><br>\n" +
            "                                            ${receiverPhone}<br>\n" +
            "                                            ${shippingAddress}\n" +
            "                                        </p>\n" +
            "                                    </td>\n" +
            "                                    <td width=\"50%\" valign=\"top\" style=\"padding-left: 10px;\">\n" +
            "                                        <h3 style=\"margin: 0 0 10px 0; font-size: 14px; text-transform: uppercase; color: #64748b;\">Phương thức vận chuyển</h3>\n" +
            "                                        <p style=\"margin: 0; font-size: 13px; line-height: 1.6; color: #0f172a;\">\n" +
            "                                            Giao hàng tận nơi (Tiêu chuẩn)\n" +
            "                                        </p>\n" +
            "                                    </td>\n" +
            "                                </tr>\n" +
            "                            </table>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                    <tr>\n" +
            "                        <td style=\"background-color: #f8fafc; padding: 20px; text-align: center; font-size: 12px; color: #94a3b8; border-top: 1px solid #e2e8f0;\">\n" +
            "                            <p style=\"margin: 0 0 5px 0;\">Mọi thắc mắc vui lòng liên hệ hotline: <strong>0123456789</strong></p>\n" +
            "                            <p style=\"margin: 0;\">© 2026 WatchStore. All rights reserved.</p>\n" +
            "                        </td>\n" +
            "                    </tr>\n" +
            "\n" +
            "                </table>\n" +
            "            </td>\n" +
            "        </tr>\n" +
            "    </table>\n" +
            "</body>\n" +
            "</html>";

    // Gửi email xác nhận đơn hàng kèm chi tiết thanh toán và giao nhận.
    @Async
    public void sendOrderConfirmationEmail(OrderResponse order, String customerEmail, String customerName,
                                           BigDecimal totalItemPrice, BigDecimal shippingFee, BigDecimal discountAmount,
                                           String receiverName, String receiverPhone, String shippingAddress, String paymentMethod) {

        // Gửi email bất đồng bộ để không giữ luồng xử lý đơn hàng.
        try {
            if (customerEmail == null || customerEmail.trim().isEmpty()) {
                logger.warn("Customer email is missing for order #{}", order.getId());
                return;
            }

            DecimalFormat moneyFormat = new DecimalFormat("#,###");
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            String html = HTML_TEMPLATE;
            html = html.replace("${customerName}", customerName != null ? customerName : "Quý khách");
            html = html.replace("${orderId}", order.getId() != null ? order.getId() : "");
            html = html.replace("${orderDate}", order.getCreatedAt() != null ? order.getCreatedAt().format(dateFormatter) : "");
            html = html.replace("${receiverName}", receiverName != null ? receiverName : customerName);
            html = html.replace("${receiverPhone}", receiverPhone != null ? receiverPhone : "");
            html = html.replace("${shippingAddress}", shippingAddress != null ? shippingAddress : "");
            html = html.replace("${paymentMethod}", paymentMethod != null ? paymentMethod : "Thanh toán khi nhận hàng");

            html = html.replace("${totalItemPrice}", totalItemPrice != null ? moneyFormat.format(totalItemPrice) : "0");
            html = html.replace("${shippingFee}", shippingFee != null ? moneyFormat.format(shippingFee) : "0");
            html = html.replace("${discountAmount}", discountAmount != null ? moneyFormat.format(discountAmount) : "0");
            html = html.replace("${finalAmount}", order.getTotalAmount() != null ? moneyFormat.format(order.getTotalAmount()) : "0");

            StringBuilder productsHtml = new StringBuilder();
            if (order.getDetails() != null) {
                for (OrderDetailResponse detail : order.getDetails()) {
                    String productName = detail.getProductName() != null ? detail.getProductName() : "Sản phẩm";
                    String sku = detail.getSku() != null ? detail.getSku() : "";
                    BigDecimal price = detail.getPriceAtPurchase() != null ? detail.getPriceAtPurchase() : BigDecimal.ZERO;
                    int quantity = detail.getQuantity() != null ? detail.getQuantity() : 1;
                    BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(quantity));

                    productsHtml.append("<tr>\n")
                            .append("<td style=\"border-bottom: 1px solid #e2e8f0; padding: 12px 0;\">\n")
                            .append("<span style=\"font-weight: bold; color: #0f172a; display: block;\">").append(productName).append("</span>\n")
                            .append("<small style=\"color: #64748b;\">Mã SKU: ").append(sku).append("</small>\n")
                            .append("</td>\n")
                            .append("<td align=\"center\" style=\"border-bottom: 1px solid #e2e8f0; padding: 12px 0; color: #0f172a;\">").append(quantity).append("</td>\n")
                            .append("<td align=\"right\" style=\"border-bottom: 1px solid #e2e8f0; padding: 12px 0; font-weight: bold; color: #0f172a;\">").append(moneyFormat.format(lineTotal)).append(" đ</td>\n")
                            .append("</tr>\n");
                }
            }

            html = html.replace("${productsList}", productsHtml.toString());

            sendMailClient.sendHtmlEmail(customerEmail, "Xác nhận đơn hàng thành công #" + order.getId(), html);
            logger.info("Sent order confirmation email for order #{}", order.getId());

        // Chỉ ghi log khi email lỗi để không rollback đơn đã lưu.
        } catch (Exception e) {
            logger.error("Failed to send order confirmation email to {}", customerEmail, e);
        }
    }

    // Gửi email thông báo đơn đã bàn giao cho đơn vị vận chuyển.
    @Async
    public void sendOrderShippedEmail(OrderResponse order, String customerEmail, String customerName,
                                      String receiverName, String receiverPhone, String shippingAddress,
                                      String shippingProvider) {

        // Gửi thông tin vận chuyển và mã đơn cho khách hàng.
        try {
            if (customerEmail == null || customerEmail.trim().isEmpty()) {
                logger.warn("Customer email is missing for order #{}", order.getId());
                return;
            }

            String html = SHIPPED_HTML_TEMPLATE;
            html = html.replace("${orderId}", order.getId() != null ? order.getId() : "");
            html = html.replace("${customerName}", customerName != null ? customerName : "Quý khách");
            html = html.replace("${shippingProvider}", shippingProvider != null ? shippingProvider : "Đối tác vận chuyển");
            html = html.replace("${receiverName}", receiverName != null ? receiverName : customerName);
            html = html.replace("${receiverPhone}", receiverPhone != null ? receiverPhone : "");
            html = html.replace("${shippingAddress}", shippingAddress != null ? shippingAddress : "");

            StringBuilder productsHtml = new StringBuilder();
            if (order.getDetails() != null) {
                for (OrderDetailResponse detail : order.getDetails()) {
                    String productName = detail.getProductName() != null ? detail.getProductName() : "Sản phẩm";
                    int quantity = detail.getQuantity() != null ? detail.getQuantity() : 1;
                    String imageUrl = "https://via.placeholder.com/50"; // Placeholder image

                    productsHtml.append("<tr>\n")
                            .append("<td width=\"60\" valign=\"top\">\n")
                            .append("<img src=\"").append(imageUrl).append("\" alt=\"").append(productName).append("\" width=\"50\" height=\"50\" style=\"border-radius: 4px; border: 1px solid #e2e8f0; object-fit: cover;\">\n")
                            .append("</td>\n")
                            .append("<td valign=\"top\" style=\"padding-left: 10px;\">\n")
                            .append("<p style=\"margin: 0 0 5px 0; font-size: 14px; font-weight: bold; color: #0f172a;\">").append(productName).append("</p>\n")
                            .append("<p style=\"margin: 0; font-size: 13px; color: #64748b;\">Số lượng: ").append(quantity).append("</p>\n")
                            .append("</td>\n")
                            .append("</tr>\n");
                }
            }

            html = html.replace("${productsList}", productsHtml.toString());

            sendMailClient.sendHtmlEmail(customerEmail, "Đơn hàng #" + order.getId() + " đang trên đường giao đến bạn!", html);
            logger.info("Sent order shipped email for order #{}", order.getId());

        // Chỉ ghi log khi email lỗi để không ảnh hưởng trạng thái đơn.
        } catch (Exception e) {
            logger.error("Failed to send order shipped email to {}", customerEmail, e);
        }
    }
}
