package com.library.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/** Kết quả gửi thông báo chung đến người dùng. */
@Data
@AllArgsConstructor
public class GeneralNotificationResponse {
    // Khóa của yêu cầu tạo thông báo, dùng để đối chiếu kết quả.
    private String requestKey;

    // Số người dùng thuộc nhóm nhận thông báo.
    private int recipientCount;

    // Số thông báo thực tế đã được lưu trong hệ thống.
    private int storedCount;

    // Nội dung tóm tắt kết quả xử lý.
    private String message;
}
