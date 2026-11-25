package com.library.exception;

/** Lỗi cho biết đầu sách vẫn đang được sử dụng nên thao tác được yêu cầu bị từ chối. */
public class BookInUseException extends BookException {
    /** Tạo lỗi kèm lý do đầu sách không thể được thay đổi hoặc xóa. */
    public BookInUseException(String message) {

        super(message);
    }
}
