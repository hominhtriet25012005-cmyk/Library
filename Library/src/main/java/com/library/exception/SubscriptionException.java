package com.library.exception;

/** Lỗi nghiệp vụ khi đăng ký, kiểm tra hoặc hủy gói thành viên. */
public class SubscriptionException extends Exception {

    /** Tạo lỗi gói thành viên với nội dung giải thích nguyên nhân. */
    public SubscriptionException(String message) {

        super(message);
    }
}
