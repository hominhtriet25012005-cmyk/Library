package com.library.service;

import com.library.payload.dto.NotificationDTO;
import com.library.payload.dto.NotificationPreferencesDTO;
import com.library.payload.request.UpdateNotificationPreferencesRequest;
import com.library.payload.response.PageResponse;

public interface NotificationService {

    // Lấy thông báo của người dùng hiện tại, có thể chỉ lấy thông báo chưa đọc.
    PageResponse<NotificationDTO> getMyNotifications(boolean unreadOnly, int page, int size);

    // Đếm thông báo chưa đọc của người dùng hiện tại.
    long getMyUnreadCount();

    // Đánh dấu một thông báo của người dùng hiện tại là đã đọc.
    NotificationDTO markAsRead(Long notificationId);

    // Đánh dấu tất cả thông báo của người dùng hiện tại là đã đọc.
    int markAllAsRead();

    // Lấy lựa chọn nhận thông báo qua email của người dùng hiện tại.
    NotificationPreferencesDTO getMyPreferences();

    // Cập nhật lựa chọn nhận thông báo qua email của người dùng hiện tại.
    NotificationPreferencesDTO updateMyPreferences(UpdateNotificationPreferencesRequest request);
}
