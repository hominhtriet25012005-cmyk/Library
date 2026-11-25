package com.library.exception;

/** Lỗi nghiệp vụ chung khi xử lý đầu sách không thể hoàn tất. */
public class BookException extends Exception {

    /** Tạo lỗi với nội dung để thông báo cho bên gọi. */
    public BookException(String message) {

        super(message);
    }
}
