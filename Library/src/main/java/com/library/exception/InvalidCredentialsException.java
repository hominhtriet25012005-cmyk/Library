package com.library.exception;

/** Lỗi đăng nhập khi email/tên đăng nhập hoặc mật khẩu không chính xác. */
public class InvalidCredentialsException extends RuntimeException {

    // Thông báo chung để không tiết lộ cụ thể email hay mật khẩu sai.
    public static final String MESSAGE = "Email hoặc mật khẩu không chính xác.";

    // Mã lỗi ổn định để giao diện nhận biết trường hợp thông tin đăng nhập sai.
    public static final String ERROR_CODE = "AUTH_INVALID_CREDENTIALS";

    /** Tạo lỗi đăng nhập với thông báo và mã lỗi dùng chung. */
    public InvalidCredentialsException() {
        super(MESSAGE);
    }
}
