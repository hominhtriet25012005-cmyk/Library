package com.library.domain;

/** Các trạng thái theo dõi tiến trình của một giao dịch thanh toán. */
public enum PaymentStatus {

    /** Giao dịch đã được tạo nhưng chưa có kết quả xác nhận. */
    PENDING,

    /** Cổng thanh toán đã xác nhận giao dịch thành công. */
    SUCCESS,

    /** Giao dịch thất bại hoặc bị cổng thanh toán từ chối. */
    FAILED,

    /** Giao dịch đã bị hủy trước khi thanh toán hoàn tất. */
    CANCELLED,

    /** Khoản tiền đã được hoàn lại sau khi thanh toán. */
    REFUNDED,

    /** Cổng thanh toán đang xử lý giao dịch và chưa trả kết quả cuối cùng. */
    PROCESSING
}
