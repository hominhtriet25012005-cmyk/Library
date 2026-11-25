package com.library.exception;

/** Lỗi nghiệp vụ khi đăng ký, đăng nhập hoặc quản lý tài khoản người dùng. */
public class UserException extends Exception {

    /** Tạo lỗi tài khoản với nội dung giải thích nguyên nhân. */
    public UserException(String message) {

        super(message);
    }
}
