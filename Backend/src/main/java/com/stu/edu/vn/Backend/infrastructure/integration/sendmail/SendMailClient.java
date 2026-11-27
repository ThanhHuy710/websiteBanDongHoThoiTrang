package com.stu.edu.vn.Backend.infrastructure.integration.sendmail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendMailClient {

    private final JavaMailSender mailSender;
    @Async
    public void sendEmailSimple(String to, String subject, String text) {
        //dùng SimpleMailMessage Chỉ có chữ đen nền trắng thông thường
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlBody) throws MessagingException {
        sendHtmlEmailSynchronously(to, subject, htmlBody);
    }

    // Gửi đồng bộ khi nghiệp vụ chỉ được tiếp tục sau khi email đã gửi thành công.
    public void sendHtmlEmailSynchronously(String to, String subject, String htmlBody) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();

        //chuẩn tiếng việt
        MimeMessageHelper helper =
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);

        mailSender.send(message);
    }
}
