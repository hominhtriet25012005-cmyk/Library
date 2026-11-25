package com.library.exception;

/** Lỗi nghiệp vụ khi tạo, sửa, tìm hoặc xóa chủ đề kinh sách. */
public class GenreException extends Exception {

    /** Tạo lỗi chủ đề với nội dung giải thích nguyên nhân. */
    public GenreException(String message) {

        super(message);
    }
}
