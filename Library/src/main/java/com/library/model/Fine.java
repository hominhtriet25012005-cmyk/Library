package com.library.model;

import com.library.domain.FineStatus;
import com.library.domain.FineType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import java.sql.Types;

import java.time.LocalDateTime;

/** Entity lưu khoản phạt phát sinh từ một lượt mượn trong bảng fines. */
@Entity
@Table(name = "fines", uniqueConstraints = @UniqueConstraint(
        name = "uq_fines_book_loan_type", columnNames = {"book_loan_id", "type"}))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Fine {

    // Mã khoản phạt, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Người chịu khoản phạt.
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Lượt mượn làm phát sinh khoản phạt.
    @ManyToOne(optional = false)
    @JoinColumn(name = "book_loan_id", nullable = false)
    private BookLoan bookLoan;

    // Loại khoản phạt, ví dụ quá hạn, mất sách hoặc làm hư sách.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 30)
    private FineType type;

    // Tổng số tiền phải nộp, tính bằng đồng.
    @Column(nullable = false)
    private Long amount;

    // Tổng số tiền đã được thanh toán.
    @Column(name = "amount_paid", nullable = false)
    @Builder.Default
    private Long amountPaid = 0L;

    // Trạng thái thanh toán của khoản phạt.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private FineStatus status = FineStatus.PENDING;

    // Lý do phát sinh khoản phạt.
    @Column(length = 500)
    private String reason;

    // Ghi chú bổ sung về khoản phạt.
    @Column(length = 1000)
    private String notes;

    // Admin đã miễn khoản phạt, nếu khoản phạt được miễn.
    @ManyToOne
    @JoinColumn(name = "waived_by")
    private User waivedBy;

    // Thời điểm khoản phạt được miễn.
    @Column(name = "waived_at")
    private LocalDateTime waivedAt;

    // Lý do Admin miễn khoản phạt.
    @Column(name = "waiver_reason", length = 500)
    private String waiverReason;

    // Thời điểm khoản phạt được thanh toán đủ.
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    // Admin xử lý việc ghi nhận thanh toán.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by")
    private User processedBy;

    // Mã giao dịch thanh toán dùng để đối chiếu.
    @Column(name = "transaction_id", length = 100)
    private String transactionId;

    // Thời điểm tạo khoản phạt.
    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    // Thời điểm khoản phạt được cập nhật gần nhất.
    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** Ghi nhận một phần hoặc toàn bộ số tiền được thanh toán cho khoản phạt. */
    public void applyPayment(Long paymentAmount) {
        if (paymentAmount == null || paymentAmount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }

        if ((status != FineStatus.PENDING && status != FineStatus.PARTIALLY_PAID)
                || amount == null || amountPaid == null || amountPaid < 0 || amountPaid > amount
                || paymentAmount > amount - amountPaid) {
            throw new IllegalArgumentException("Fine is not payable or payment exceeds outstanding balance");
        }
        amountPaid += paymentAmount;
        status = amountPaid.equals(amount) ? FineStatus.PAID : FineStatus.PARTIALLY_PAID;
        if (status == FineStatus.PAID) paidAt = LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
    }

    /** Chuyển khoản phạt sang trạng thái đã miễn và lưu người miễn cùng lý do. */
    public void waive(User admin, String reason) {
        this.status = FineStatus.WAIVED;
        this.waivedBy = admin;
        this.waivedAt = LocalDateTime.now();
        this.waiverReason = reason;
    }
}
