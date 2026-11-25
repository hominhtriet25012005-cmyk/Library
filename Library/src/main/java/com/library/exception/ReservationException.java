package com.library.exception;

/** Lỗi nghiệp vụ khi tạo, tìm hoặc xử lý yêu cầu đặt giữ sách. */
public class ReservationException extends Exception {
    /** Tạo lỗi đặt giữ với nội dung giải thích nguyên nhân. */
    public ReservationException(String message) {
        super(message); }
}
