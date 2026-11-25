package com.library.exception;

/** Lỗi dữ liệu đầu vào đã xác định, có thể trả thông báo cho người gửi yêu cầu. */
public class InvalidRequestException extends RuntimeException {
    // Mã lỗi để giao diện hoặc bên gọi xác định nguyên nhân theo chương trình.
    private final String errorCode;

    /** Tạo lỗi yêu cầu sai định dạng hoặc không đáp ứng điều kiện đầu vào. */
    public InvalidRequestException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /** Trả về mã lỗi gắn với yêu cầu không hợp lệ. */
    public String getErrorCode() {
        return errorCode;
    }
}
