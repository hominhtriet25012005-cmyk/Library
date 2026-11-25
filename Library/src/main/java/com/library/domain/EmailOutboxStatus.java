package com.library.domain;

/** Các trạng thái của email đang chờ gửi trong hàng xử lý. */
public enum EmailOutboxStatus {
    /** Email đã được xếp hàng nhưng chưa được xử lý gửi. */
    PENDING,
    /** Tiến trình gửi đang lấy email này để xử lý. */
    PROCESSING,
    /** Email đã được hệ thống gửi đi thành công. */
    SENT,
    /** Lần gửi email gặp lỗi và chưa được gửi thành công. */
    FAILED,
    /** Email bị hủy nên sẽ không tiếp tục được gửi. */
    CANCELLED
}
