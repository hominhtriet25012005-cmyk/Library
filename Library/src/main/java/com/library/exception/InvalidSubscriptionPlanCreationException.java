package com.library.exception;

/** Lỗi khi yêu cầu tạo gói thành viên mới cố gửi ID của một gói đã có. */
public class InvalidSubscriptionPlanCreationException extends RuntimeException {
    // Mã lỗi để giao diện nhận biết trường hợp không được gửi ID lúc tạo mới.
    public static final String ERROR_CODE = "SUBSCRIPTION_PLAN_ID_NOT_ALLOWED";

    /** Tạo lỗi cùng hướng dẫn dùng chức năng cập nhật nếu muốn sửa gói đã tồn tại. */
    public InvalidSubscriptionPlanCreationException() {
        super("Không được gửi ID khi tạo gói thành viên mới. Vui lòng dùng chức năng sửa nếu muốn cập nhật gói đã tồn tại.");
    }
}
