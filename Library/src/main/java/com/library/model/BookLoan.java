package com.library.model;

import com.library.domain.BookLoanStatus;
import com.library.domain.BookLoanType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import java.sql.Types;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Entity lưu một lượt mượn sách trong bảng book_loans. */
@Entity
@Table(name = "book_loans")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookLoan {

    // Mã lượt mượn, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản thực hiện lượt mượn.
    @JoinColumn(name = "user_id", nullable = false)
    @ManyToOne(optional = false)
    private User user;

    // Đầu sách được mượn.
    @JoinColumn(name = "book_id", nullable = false)
    @ManyToOne(optional = false)
    private Book book;

    // Nguồn tạo lượt mượn, chẳng hạn được Admin cấp hoặc phát sinh từ đặt giữ.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 30)
    private BookLoanType type;

    // Trạng thái hiện tại của lượt mượn.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 30)
    private BookLoanStatus status;

    // Ngày bắt đầu tính thời hạn mượn.
    @Column(name = "checkout_date", nullable = false)
    private LocalDate checkoutDate;

    // Ngày cuối cùng người dùng phải trả sách.
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    // Ngày sách được ghi nhận đã trả, nếu lượt mượn đã kết thúc.
    @Column(name = "return_date")
    private LocalDate returnDate;

    // Thời điểm người dùng gửi yêu cầu trả sách.
    @Column(name = "return_requested_at")
    private LocalDateTime returnRequestedAt;

    // Ghi chú người dùng gửi kèm yêu cầu trả sách.
    @Column(name = "return_request_note", length = 500)
    private String returnRequestNote;

    // Thời điểm thư viện hoàn tất tiếp nhận sách trả.
    @Column(name = "checked_in_at")
    private LocalDateTime checkedInAt;

    // Tài khoản Admin xác nhận tiếp nhận sách.
    @JoinColumn(name = "checked_in_by")
    @ManyToOne(fetch = FetchType.LAZY)
    private User checkedInBy;

    // Ghi chú tình trạng sách sau khi Admin kiểm tra.
    @Column(name = "inspection_note", length = 500)
    private String inspectionNote;

    // Số lần lượt mượn này đã được gia hạn.
    @Column(name = "renewal_count", nullable = false)
    @Builder.Default
    private Integer renewalCount = 0;

    // Số lần gia hạn tối đa được phép cho lượt mượn.
    @Column(name = "max_renewals", nullable = false)
    @Builder.Default
    private Integer maxRenewals = 2;

    // Ghi chú chung về lượt mượn.

    @Column(length = 500)
    private String notes;

    // Cờ cho biết lượt mượn đã quá hạn hay chưa.
    @Column(name = "is_overdue", nullable = false)
    @Builder.Default
    private Boolean isOverdue = false;

    // Số ngày quá hạn được hệ thống ghi nhận.
    @Column(name = "overdue_days", nullable = false)
    @Builder.Default
    private Integer overdueDays = 0;

    // Thời điểm tạo lượt mượn.
    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    // Thời điểm lượt mượn được cập nhật gần nhất.
    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** Cho biết lượt mượn còn đang lưu hành, chưa được hoàn tất trả hay không. */
    public boolean isActive() {
        return status == BookLoanStatus.CHECKED_OUT
                || status == BookLoanStatus.OVERDUE;
    }

    /** Kiểm tra lượt mượn hiện có đủ điều kiện để gia hạn hay không. */
    public boolean canRenew() {
        return status == BookLoanStatus.CHECKED_OUT
                && !Boolean.TRUE.equals(isOverdue)
                && !isReturnPending()
                && dueDate != null && !dueDate.isBefore(LocalDate.now())
                && renewalCount < maxRenewals;
    }

    /** Cho biết người dùng đã gửi yêu cầu trả nhưng Admin chưa tiếp nhận sách hay chưa. */
    public boolean isReturnPending() {
        return returnRequestedAt != null && checkedInAt == null;
    }
}
