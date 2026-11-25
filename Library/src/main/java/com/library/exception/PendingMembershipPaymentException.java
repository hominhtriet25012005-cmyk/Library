package com.library.exception;

/** Lỗi khi người dùng còn đơn thanh toán gói thành viên chưa hoàn tất. */
public class PendingMembershipPaymentException extends BusinessConflictException {
    // Mã đơn thanh toán đang chờ người dùng kiểm tra hoặc hoàn tất.
    private final Long paymentId;

    /** Tạo lỗi xung đột và cung cấp mã đơn thanh toán đang chờ xử lý. */
    public PendingMembershipPaymentException(Long paymentId) {
        super("MEMBERSHIP_PAYMENT_PENDING", "Bạn đang có đơn thanh toán gói thành viên #" + paymentId
                + " chưa hoàn tất. Vui lòng kiểm tra đơn này trước khi mua gói khác. "
                + "Chỉ tạo đơn mới khi đơn cũ đã được xác nhận hủy hoặc thất bại.");
        this.paymentId = paymentId;
    }

    /** Trả về mã đơn thanh toán chưa hoàn tất. */
    public Long getPaymentId() { return paymentId; }
}
