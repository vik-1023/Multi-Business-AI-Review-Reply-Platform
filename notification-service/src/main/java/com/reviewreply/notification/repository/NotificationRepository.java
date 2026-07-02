package com.reviewreply.notification.repository;

import com.reviewreply.notification.entity.Notification;
import com.reviewreply.notification.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserId(Long userId, Pageable pageable);

    Page<Notification> findByBusinessId(Long businessId, Pageable pageable);

    Page<Notification> findByUserIdAndBusinessId(Long userId, Long businessId, Pageable pageable);

    Page<Notification> findByType(NotificationType type, Pageable pageable);
}
