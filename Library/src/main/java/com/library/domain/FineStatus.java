package com.library.domain;

/** Các trạng thái thanh toán của một khoản phạt. */
public enum FineStatus {

    /** Khoản phạt đã được lập nhưng chưa được thanh toán. */
    PENDING,

    /** Đã thanh toán một phần nhưng vẫn còn số dư phải trả. */
    PARTIALLY_PAID,

    /** Khoản phạt đã được thanh toán đầy đủ. */
    PAID,

    /** Quản trị viên đã miễn khoản phạt; người dùng không cần thanh toán khoản này. */
    WAIVED
}
