package com.library.exception;

/** Lỗi khi tham số trang, số dòng hoặc sắp xếp của API phân trang không hợp lệ. */
public class InvalidPaginationException extends RuntimeException {

    // Mã lỗi dùng thống nhất cho các tham số phân trang không hợp lệ.
    public static final String ERROR_CODE = "INVALID_PAGINATION_REQUEST";

    /** Tạo lỗi phân trang với nội dung cụ thể để trả về cho bên gọi. */
    public InvalidPaginationException(String message) {
        super(message);
    }
}
