package com.reviewreply.notification.controller;

import com.reviewreply.common.dto.ApiResponse;
import com.reviewreply.common.dto.PageResponse;
import com.reviewreply.notification.dto.DailySummaryRequest;
import com.reviewreply.notification.dto.NotificationResponse;
import com.reviewreply.notification.dto.ReplyApprovalRequest;
import com.reviewreply.notification.dto.SendEmailRequest;
import com.reviewreply.notification.enums.NotificationType;
import com.reviewreply.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Notification management and email delivery")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/email")
    @Operation(summary = "Send a generic email notification")
    public ResponseEntity<ApiResponse<NotificationResponse>> sendEmail(
            @Valid @RequestBody SendEmailRequest request) {
        NotificationResponse response = notificationService.sendEmailNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Email notification sent", response));
    }

    @PostMapping("/reply-approval")
    @Operation(summary = "Send a reply approval notification")
    public ResponseEntity<ApiResponse<NotificationResponse>> sendReplyApproval(
            @Valid @RequestBody ReplyApprovalRequest request) {
        NotificationResponse response = notificationService.sendReplyApprovalNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Reply approval notification sent", response));
    }

    @PostMapping("/daily-summary")
    @Operation(summary = "Send a daily summary report notification")
    public ResponseEntity<ApiResponse<NotificationResponse>> sendDailySummary(
            @Valid @RequestBody DailySummaryRequest request) {
        NotificationResponse response = notificationService.sendDailySummaryNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Daily summary notification sent", response));
    }

    @GetMapping
    @Operation(summary = "Get notification history with pagination")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getNotificationHistory(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long businessId,
            @RequestParam(required = false) NotificationType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<NotificationResponse> history = notificationService.getNotificationHistory(
                userId, businessId, type, page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a notification by ID")
    public ResponseEntity<ApiResponse<NotificationResponse>> getNotificationById(@PathVariable Long id) {
        NotificationResponse response = notificationService.getNotificationById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
