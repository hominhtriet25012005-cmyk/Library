package com.library.domain;

/** Loại thao tác được ghi nhận trong lịch sử mượn và trả sách. */
public enum BookLoanType {

    /** Ghi nhận bắt đầu lượt mượn sau khi quản trị viên giao sách. */
    CHECKOUT,

    /** Ghi nhận việc gia hạn thời hạn trả của lượt mượn. */
    RENEWAL,

    /** Ghi nhận việc tiếp nhận và hoàn tất trả sách. */
    RETURN
}
