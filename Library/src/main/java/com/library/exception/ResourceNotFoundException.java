package com.library.exception;

/** Lỗi khi không tìm thấy dữ liệu mà yêu cầu cần truy cập. */
public class ResourceNotFoundException extends RuntimeException {

    // Mã lỗi để bên gọi nhận biết loại dữ liệu không được tìm thấy.
    private final String errorCode;

    /** Tạo lỗi không tìm thấy với mã lỗi và thông báo cụ thể. */
    public ResourceNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /** Trả về mã lỗi không tìm thấy dữ liệu. */
    public String getErrorCode() {
        return errorCode;
    }
}
