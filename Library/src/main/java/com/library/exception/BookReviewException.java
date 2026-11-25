package com.library.exception;

/** Lỗi nghiệp vụ khi tạo, sửa hoặc xóa đánh giá sách. */
public class BookReviewException extends Exception {
    // Mã HTTP cần trả về cho tình huống lỗi này.
    private final org.springframework.http.HttpStatus status;

    /** Tạo lỗi đánh giá với mã HTTP mặc định là 400 Bad Request. */
    public BookReviewException(String message) {
        this(message, org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    /** Tạo lỗi đánh giá với thông báo và mã HTTP do nơi phát sinh xác định. */
    public BookReviewException(String message, org.springframework.http.HttpStatus status) {
        super(message);
        this.status = status;
    }

    /** Trả về mã HTTP gắn với lỗi đánh giá. */
    public org.springframework.http.HttpStatus getStatus() { return status; }
}
