package com.reviewreply.notification.service;

import com.reviewreply.common.exception.BusinessException;
import com.reviewreply.notification.entity.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(Notification notification) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(notification.getRecipientEmail());
            message.setSubject(notification.getSubject());
            message.setText(notification.getMessage());
            mailSender.send(message);

            notification.setSent(true);
            notification.setSentAt(LocalDateTime.now());
            log.info("Email sent to {} for notification {}", notification.getRecipientEmail(), notification.getId());
        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", notification.getRecipientEmail(), ex.getMessage());
            throw new BusinessException("Failed to send email: " + ex.getMessage());
        }
    }
}
