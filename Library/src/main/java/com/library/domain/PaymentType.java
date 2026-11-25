package com.library.domain;

/** Nhóm nghiệp vụ mà một giao dịch thanh toán dùng để chi trả. */
public enum PaymentType {

    /** Thanh toán một khoản tiền phạt của lượt mượn. */
    FINE,

    /** Thanh toán phí đăng ký gói thành viên. */
    MEMBERSHIP
}
