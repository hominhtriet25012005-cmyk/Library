package com.library.domain;

/** Mức độ hư hỏng do quản trị viên xác định khi tiếp nhận và kiểm tra sách. */
public enum BookDamageLevel {
    /** Hư hỏng nhẹ; cần ghi nhận để xử lý theo quy định của thư viện. */
    LIGHT,
    /** Hư hỏng nặng; có thể cần áp dụng mức bồi thường tương ứng. */
    SEVERE
}
