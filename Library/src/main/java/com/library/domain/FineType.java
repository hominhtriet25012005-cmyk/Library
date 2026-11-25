package com.library.domain;

/** Nguyên nhân hoặc nhóm phí của một khoản phạt. */
public enum FineType {

    /** Phạt do trả sách sau hạn. */
    OVERDUE,

    /** Phạt do sách bị hư hại khi được trả. */
    DAMAGE,

    /** Khoản bồi hoàn do sách bị mất. */
    LOSS,

    /** Phí xử lý nghiệp vụ hoặc phí hành chính nếu được áp dụng. */
    PROCESSING
}
