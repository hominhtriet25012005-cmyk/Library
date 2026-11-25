package com.library.payload.response;

/**
 * Phản hồi số lượng thông báo người dùng chưa đọc.
 * @param unreadCount tổng số thông báo chưa đọc
 */
public record UnreadNotificationCountResponse(long unreadCount) {
}
