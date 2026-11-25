package com.library.service;

import com.library.domain.NotificationEventType;
import com.library.domain.UserRole;

public interface NotificationPublisher {

    // Gửi thông báo lên chuông của các tài khoản thuộc vai trò, không gửi email.
    void publishInAppToRole(UserRole role, Long createdByUserId,
            NotificationEventType eventType, String title, String message,
            String actionUrl, String sourceType, Long sourceId, String occurrenceKey);

    // Tạo thông báo cho một người nhận cụ thể, có thể gắn với sự kiện nghiệp vụ để tránh gửi trùng.
    void publish(
            Long recipientUserId,
            Long createdByUserId,
            NotificationEventType eventType,
            String title,
            String message,
            String actionUrl,
            String sourceType,
            Long sourceId,
            String occurrenceKey);

    // Tạo thông báo cho các tài khoản thuộc một vai trò.
    void publishToRole(
            UserRole role,
            Long createdByUserId,
            NotificationEventType eventType,
            String title,
            String message,
            String actionUrl,
            String sourceType,
            Long sourceId,
            String occurrenceKey);

    // Gửi thông báo chung đến bạn đọc mà không gửi email.
    default int publishGeneralAnnouncement(
            Long adminUserId,
            String requestKey,
            String title,
            String message,
            String actionUrl) {
        return publishGeneralAnnouncement(adminUserId, requestKey, title, message, actionUrl, false);
    }

    // Gửi thông báo chung và cho phép chọn có gửi email cho người nhận hay không.
    int publishGeneralAnnouncement(
            Long adminUserId,
            String requestKey,
            String title,
            String message,
            String actionUrl,
            boolean sendEmail);
}
