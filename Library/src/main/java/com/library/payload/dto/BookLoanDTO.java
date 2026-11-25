package com.library.payload.dto;

import com.library.domain.BookLoanStatus;
import com.library.domain.BookLoanType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dữ liệu một lượt mượn sách, gồm người mượn, sách, trả sách và tình trạng quá hạn. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookLoanDTO {


    // Mã lượt mượn.
    private Long id;

    // Mã tài khoản người mượn.
    private Long userId;

    // Họ tên người mượn.
    private String userName;

    // Email người mượn.
    private String userEmail;

    // Mã đầu sách được mượn.
    private Long bookId;

    // Tên đầu sách được mượn.
    private String bookTitle;

    // Mã ISBN của đầu sách được mượn.
    private String bookIsbn;

    // Tác giả của đầu sách được mượn.
    private String bookAuthor;

    // Đường dẫn ảnh bìa của đầu sách.
    private String bookCoverImage;

    // Hình thức tạo lượt mượn.
    private BookLoanType type;

    // Trạng thái hiện tại của lượt mượn.
    private BookLoanStatus status;

    // Ngày bắt đầu lượt mượn.
    private LocalDate checkoutDate;

    // Hạn cuối phải trả sách.
    private LocalDate dueDate;

    // Số ngày còn lại đến hạn trả; giá trị được tính khi tạo phản hồi.
    private Long remainingDays;

    // Ngày Admin ghi nhận sách đã được trả.
    private LocalDate returnDate;

    // Thời điểm người mượn gửi yêu cầu trả sách.
    private LocalDateTime returnRequestedAt;

    // Ghi chú người mượn gửi kèm yêu cầu trả sách.
    private String returnRequestNote;

    // Cho biết yêu cầu trả sách đang chờ Admin tiếp nhận hay không.
    private Boolean returnPending;

    // Thời điểm Admin hoàn tất tiếp nhận và kiểm tra sách.
    private LocalDateTime checkedInAt;

    // Mã tài khoản Admin đã xác nhận nhận sách.
    private Long checkedInById;

    // Ghi chú kiểm tra tình trạng sách khi nhận lại.
    private String inspectionNote;

    // Số lần lượt mượn đã được gia hạn.
    private Integer renewalCount;

    // Số lần gia hạn tối đa được phép.
    private Integer maxRenewals;

    // Ghi chú chung của lượt mượn.
    private String notes;

    // Cho biết lượt mượn đã quá hạn hay chưa.
    private Boolean isOverdue;

    // Số ngày quá hạn hiện tại.
    private Integer overdueDays;

    // Thời điểm lượt mượn được tạo.
    private LocalDateTime createdAt;

    // Thời điểm lượt mượn được cập nhật gần nhất.
    private LocalDateTime updatedAt;
}

