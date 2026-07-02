package com.reviewreply.notification.service;

import com.reviewreply.notification.dto.DailySummaryRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailySummaryScheduler {

    private static final Logger log = LoggerFactory.getLogger(DailySummaryScheduler.class);

    private final NotificationService notificationService;
    private final boolean enabled;
    private final String defaultRecipient;

    public DailySummaryScheduler(NotificationService notificationService,
                                 @Value("${notification.daily-summary.enabled:false}") boolean enabled,
                                 @Value("${notification.daily-summary.default-recipient}") String defaultRecipient) {
        this.notificationService = notificationService;
        this.enabled = enabled;
        this.defaultRecipient = defaultRecipient;
    }

    @Scheduled(cron = "${notification.daily-summary.cron:0 0 8 * * *}")
    public void sendScheduledDailySummary() {
        if (!enabled) {
            log.debug("Scheduled daily summary is disabled");
            return;
        }

        log.info("Running scheduled daily summary notification");

        DailySummaryRequest request = new DailySummaryRequest();
        request.setUserId(0L);
        request.setBusinessId(null);
        request.setRecipientEmail(defaultRecipient);
        request.setBusinessName("All Businesses");
        request.setNewReviewsCount(0);
        request.setPendingRepliesCount(0);
        request.setApprovedRepliesCount(0);
        request.setRejectedRepliesCount(0);
        request.setSummaryDetails(
                "This is an automated daily summary placeholder. "
                        + "Integrate with review-service to populate live metrics."
        );

        notificationService.sendDailySummaryNotification(request);
        log.info("Scheduled daily summary notification sent to {}", defaultRecipient);
    }
}
