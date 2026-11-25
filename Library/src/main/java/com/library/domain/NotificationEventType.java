package com.library.domain;

/** Loại sự kiện dùng để xác định nội dung thông báo cần tạo hoặc gửi. */
public enum NotificationEventType {
    /** Gửi hướng dẫn xác minh địa chỉ email của tài khoản. */
    EMAIL_VERIFICATION,
    /** Nhắc bạn đọc khi ngày đến hạn trả sách sắp tới. */
    LOAN_DUE_SOON,
    /** Nhắc bạn đọc vào đúng ngày phải trả sách. */
    LOAN_DUE_TODAY,
    /** Báo lượt mượn đã quá hạn trả. */
    LOAN_OVERDUE,
    /** Báo bạn đọc đã gửi yêu cầu trả sách để quản trị viên tiếp nhận. */
    RETURN_REQUESTED,
    /** Báo sách đã được quản trị viên nhận trả và kiểm tra. */
    RETURN_CHECKED_IN,
    /** Báo khoản phạt mới phát sinh từ lượt mượn. */
    FINE_CREATED,
    /** Báo một phần tiền phạt đã được thanh toán. */
    FINE_PARTIALLY_PAID,
    /** Báo khoản tiền phạt đã được thanh toán đủ. */
    FINE_PAID,
    /** Báo yêu cầu đặt giữ sách đã được tạo. */
    RESERVATION_CREATED,
    /** Báo sách đặt giữ đã sẵn sàng để bạn đọc đến nhận. */
    RESERVATION_AVAILABLE,
    /** Nhắc bạn đọc khi thời hạn nhận sách đặt giữ sắp hết. */
    RESERVATION_PICKUP_EXPIRING,
    /** Báo yêu cầu đặt giữ đã hoàn tất sau khi giao sách. */
    RESERVATION_FULFILLED,
    /** Báo yêu cầu đặt giữ đã bị hủy. */
    RESERVATION_CANCELLED,
    /** Báo thời hạn nhận sách đặt giữ đã hết. */
    RESERVATION_EXPIRED,
    /** Báo gói thành viên mới đã được kích hoạt. */
    MEMBERSHIP_ACTIVATED,
    /** Báo gói thành viên đã được gia hạn. */
    MEMBERSHIP_RENEWED,
    /** Nhắc gói thành viên sắp hết hạn. */
    MEMBERSHIP_EXPIRING,
    /** Báo gói thành viên đã hết hạn. */
    MEMBERSHIP_EXPIRED,
    /** Báo giao dịch thanh toán đã thành công. */
    PAYMENT_SUCCEEDED,
    /** Báo giao dịch thanh toán đã thất bại. */
    PAYMENT_FAILED,
    /** Thông báo chung do quản trị viên gửi đến bạn đọc. */
    GENERAL_ANNOUNCEMENT
}
