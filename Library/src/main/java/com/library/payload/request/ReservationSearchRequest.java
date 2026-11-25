package com.library.payload.request;

import com.library.domain.ReservationStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Điều kiện tìm kiếm, lọc, sắp xếp và phân trang các yêu cầu đặt giữ sách. */
@Data
@NoArgsConstructor
public class ReservationSearchRequest {

    // Lọc theo mã người đặt giữ.
    private Long userId;

    // Lọc theo mã đầu sách.
    private Long bookId;

    // Lọc theo trạng thái yêu cầu đặt giữ.
    private ReservationStatus status;

    // Nếu bật, chỉ lấy yêu cầu đang chờ hoặc đã có sách để nhận.
    private Boolean activeOnly;

    // Số trang cần lấy, bắt đầu từ 0.
    private int page = 0;

    // Số bản ghi tối đa trong một trang.
    private int size = 20;

    // Trường dùng để sắp xếp, ví dụ thời điểm đặt, thời điểm có sách, vị trí chờ hoặc trạng thái.
    private String sortBy = "reservedAt";

    // Chiều sắp xếp: ASC là tăng dần, DESC là giảm dần.
    private String sortDirection = "DESC";
}
