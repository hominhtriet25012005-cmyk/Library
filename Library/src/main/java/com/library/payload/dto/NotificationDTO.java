package com.library.payload.dto;

import com.library.domain.NotificationEventType;
import lombok.*;

import java.time.LocalDateTime;

/** Dữ liệu một thông báo hiển thị cho người dùng. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    // Mã thông báo.
    private Long id;

    // Loại sự kiện tạo ra thông báo, dùng để phân biệt nội dung thông báo.
    private NotificationEventType eventType;

    // Tiêu đề thông báo.
    private String title;

    // Nội dung chi tiết thông báo.
    private String message;

    // Đường dẫn người dùng có thể mở từ thông báo, nếu có.
    private String actionUrl;

    // Loại dữ liệu nghiệp vụ liên quan, ví dụ lượt mượn hoặc khoản phạt.
    private String sourceType;

    // Mã bản ghi nghiệp vụ liên quan.
    private Long sourceId;

    // Thời điểm người dùng đã đọc; để trống nếu chưa đọc.
    private LocalDateTime readAt;

    // Thời điểm thông báo được tạo.
    private LocalDateTime createdAt;
}
