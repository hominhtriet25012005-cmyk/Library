package com.library.exception;

/** Lỗi xung đột nghiệp vụ khi thao tác không phù hợp với trạng thái hiện tại của hệ thống. */
public class BusinessConflictException extends RuntimeException {

    // Mã định danh để giao diện hoặc bên gọi phân biệt loại xung đột.
    private final String errorCode;

    /** Tạo lỗi xung đột với mã định danh và thông báo cụ thể. */
    public BusinessConflictException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /** Trả về mã định danh của lỗi xung đột. */
    public String getErrorCode() {
        return errorCode;
    }
}
