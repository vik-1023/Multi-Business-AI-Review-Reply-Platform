package com.reviewreply.notification.service;

import com.reviewreply.common.dto.PageResponse;
import com.reviewreply.common.exception.ResourceNotFoundException;
import com.reviewreply.common.util.PageMapper;
import com.reviewreply.notification.dto.DailySummaryRequest;
import com.reviewreply.notification.dto.NotificationResponse;
import com.reviewreply.notification.dto.ReplyApprovalRequest;
import com.reviewreply.notification.dto.SendEmailRequest;
import com.reviewreply.notification.entity.Notification;
import com.reviewreply.notification.enums.NotificationType;
import com.reviewreply.notification.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository, EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    @Transactional
    public NotificationResponse sendEmailNotification(SendEmailRequest request) {
        Notification notification = buildNotification(
                request.getUserId(),
                request.getBusinessId(),
                NotificationType.EMAIL,
                request.getSubject(),
                request.getMessage(),
                request.getRecipientEmail()
        );
        return sendAndSave(notification);
    }

    @Transactional
    public NotificationResponse sendReplyApprovalNotification(ReplyApprovalRequest request) {
        String subject = "Reply Approval Required - " + request.getBusinessName();
        String message = buildReplyApprovalMessage(request);
        Notification notification = buildNotification(
                request.getUserId(),
                request.getBusinessId(),
                NotificationType.REPLY_APPROVAL,
                subject,
                message,
                request.getRecipientEmail()
        );
        return sendAndSave(notification);
    }

    @Transactional
    public NotificationResponse sendDailySummaryNotification(DailySummaryRequest request) {
        String subject = "Daily Summary Report - " + request.getBusinessName();
        String message = buildDailySummaryMessage(request);
        Notification notification = buildNotification(
                request.getUserId(),
                request.getBusinessId(),
                NotificationType.DAILY_SUMMARY,
                subject,
                message,
                request.getRecipientEmail()
        );
        return sendAndSave(notification);
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getNotificationHistory(Long userId, Long businessId,
                                                                     NotificationType type, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Notification> notifications;

        if (userId != null && businessId != null) {
            notifications = notificationRepository.findByUserIdAndBusinessId(userId, businessId, pageable);
        } else if (userId != null) {
            notifications = notificationRepository.findByUserId(userId, pageable);
        } else if (businessId != null) {
            notifications = notificationRepository.findByBusinessId(businessId, pageable);
        } else if (type != null) {
            notifications = notificationRepository.findByType(type, pageable);
        } else {
            notifications = notificationRepository.findAll(pageable);
        }

        return PageMapper.toPageResponse(notifications, this::toResponse);
    }

    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        return toResponse(notification);
    }

    private NotificationResponse sendAndSave(Notification notification) {
        notification = notificationRepository.save(notification);
        emailService.sendEmail(notification);
        notification = notificationRepository.save(notification);
        return toResponse(notification);
    }

    private Notification buildNotification(Long userId, Long businessId, NotificationType type,
                                           String subject, String message, String recipientEmail) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setBusinessId(businessId);
        notification.setType(type);
        notification.setSubject(subject);
        notification.setMessage(message);
        notification.setRecipientEmail(recipientEmail);
        return notification;
    }

    private String buildReplyApprovalMessage(ReplyApprovalRequest request) {
        return "A reply requires your approval.\n\n"
                + "Business: " + request.getBusinessName() + "\n"
                + "Review ID: " + request.getReviewId() + "\n\n"
                + "Customer Review:\n" + request.getReviewText() + "\n\n"
                + "Proposed Reply:\n" + request.getProposedReply() + "\n\n"
                + "Please log in to the Review Reply Platform to approve or reject this reply.";
    }

    private String buildDailySummaryMessage(DailySummaryRequest request) {
        return "Daily Summary Report for " + request.getBusinessName() + "\n\n"
                + "New Reviews: " + request.getNewReviewsCount() + "\n"
                + "Pending Replies: " + request.getPendingRepliesCount() + "\n"
                + "Approved Replies: " + request.getApprovedRepliesCount() + "\n"
                + "Rejected Replies: " + request.getRejectedRepliesCount() + "\n\n"
                + "Details:\n" + request.getSummaryDetails();
    }

    private NotificationResponse toResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setBusinessId(notification.getBusinessId());
        response.setType(notification.getType());
        response.setSubject(notification.getSubject());
        response.setMessage(notification.getMessage());
        response.setRecipientEmail(notification.getRecipientEmail());
        response.setSent(notification.isSent());
        response.setSentAt(notification.getSentAt());
        response.setCreatedAt(notification.getCreatedAt());
        return response;
    }
}
