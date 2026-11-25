package com.library.domain;

/** Các trạng thái trong vòng đời một yêu cầu đặt giữ kinh sách. */
public enum ReservationStatus {

    /** Yêu cầu đã được ghi nhận và đang chờ có bản sách để phục vụ. */
    PENDING,

    /** Đã có bản sách dành cho bạn đọc; thời hạn nhận sách đang diễn ra. */
    AVAILABLE,

    /** Quản trị viên đã giao sách và yêu cầu đặt giữ đã chuyển thành lượt mượn. */
    FULFILLED,

    /** Yêu cầu đặt giữ đã bị hủy và không còn nằm trong hàng chờ. */
    CANCELLED,

    /** Hết thời hạn nhận sách nhưng bạn đọc chưa đến nhận. */
    EXPIRED
}
