package com.library.exception;

/** Lỗi khi ảnh bìa sách không đạt yêu cầu về định dạng hoặc nội dung. */
public class InvalidBookCoverException extends RuntimeException {
    /** Tạo lỗi ảnh bìa với nội dung giải thích nguyên nhân không hợp lệ. */
    public InvalidBookCoverException(String message) {

        super(message);
    }
}
