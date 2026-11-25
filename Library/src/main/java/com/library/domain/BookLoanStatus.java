package com.library.domain;

/** Các trạng thái của một lượt mượn sách. */
public enum BookLoanStatus {

    /** Bạn đọc đang giữ sách và chưa hoàn tất trả sách. */
    CHECKED_OUT,

    /** Quản trị viên đã nhận sách; lượt mượn đã kết thúc. */
    RETURNED,

    /** Đã qua hạn trả mà sách vẫn chưa được nhận lại. */
    OVERDUE,

    /** Sách được xác nhận là đã mất, không thể tiếp tục lưu hành. */
    LOST,

    /** Sách được xác nhận bị hư hại khi trả hoặc kiểm tra. */
    DAMAGED

}
