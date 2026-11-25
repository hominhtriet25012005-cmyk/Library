package com.library.payload.request;

import com.library.domain.BookLoanStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Điều kiện tìm kiếm và phân trang danh sách lượt mượn sách. */
@Data
@NoArgsConstructor
public class BookLoanSearchRequest {

    // Lọc theo mã người mượn; bỏ trống để không giới hạn theo người dùng.
    @jakarta.validation.constraints.Positive(message = "ID người dùng phải là số dương.")
    private Long userId;

    // Lọc theo mã đầu sách; bỏ trống để không giới hạn theo sách.
    @jakarta.validation.constraints.Positive(message = "ID sách phải là số dương.")
    private Long bookId;

    // Lọc theo trạng thái lượt mượn.
    private BookLoanStatus status;

    // Nếu bật, chỉ lấy các lượt đã quá hạn.
    private Boolean overdueOnly;

    // Nếu bật, chỉ lấy các lượt có khoản phạt chưa thanh toán hết.
    private Boolean unpaidFinesOnly;

    // Giới hạn lượt mượn theo ngày bắt đầu.
    private LocalDate startDate;

    // Giới hạn lượt mượn theo ngày kết thúc.
    private LocalDate endDate;

    // Số trang cần lấy, bắt đầu từ 0.
    private Integer page = 0;

    // Số bản ghi tối đa trong một trang.
    private Integer size = 20;

    // Tên trường dùng để sắp xếp kết quả.
    private String sortBy = "createdAt";

    // Chiều sắp xếp: tăng dần hoặc giảm dần.
    private String sortDirection = "DESC";

    // Kiểm tra khoảng ngày hợp lệ; đây chỉ là điều kiện validation, không phải dữ liệu gửi lên.
    @com.fasterxml.jackson.annotation.JsonIgnore
    @jakarta.validation.constraints.AssertTrue(message = "Ngày bắt đầu không được sau ngày kết thúc.")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !startDate.isAfter(endDate);
    }
}
