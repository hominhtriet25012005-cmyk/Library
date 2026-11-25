package com.library.model;

import com.library.domain.PaymentGateway;
import com.library.domain.PaymentStatus;
import com.library.domain.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.LocalDateTime;

/** Entity lưu giao dịch thanh toán và liên kết giao dịch với đúng khoản cần thu. */
@Entity
@Table(name = "payments")
@org.hibernate.annotations.Check(name = "chk_payments_target", constraints =
        "(payment_type = 'MEMBERSHIP' AND subscription_id IS NOT NULL "
        + "AND fine_id IS NULL AND book_loan_id IS NULL) OR "
        + "(payment_type = 'FINE' AND subscription_id IS NULL "
        + "AND fine_id IS NOT NULL AND book_loan_id IS NOT NULL)")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Payment {

    // Mã giao dịch thanh toán, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản thực hiện thanh toán.
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Đăng ký gói thành viên được thanh toán; dùng cho giao dịch MEMBERSHIP.
    @ManyToOne
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    // Lượt mượn liên quan đến khoản phạt; dùng cho giao dịch FINE.
    @ManyToOne
    @JoinColumn(name = "book_loan_id")
    private BookLoan bookLoan;

    // Khoản phạt được thanh toán; dùng cho giao dịch FINE.
    @ManyToOne
    @JoinColumn(name = "fine_id")
    private Fine fine;

    // Mục đích thanh toán: gói thành viên hoặc khoản phạt.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(name = "payment_type", nullable = false, length = 30)
    private PaymentType paymentType;

    // Trạng thái hiện tại của giao dịch.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 30)
    private PaymentStatus status;

    // Cổng thanh toán được dùng cho giao dịch.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 30)
    private PaymentGateway gateway;

    // Số tiền thanh toán.
    @Column(nullable = false)
    private Long amount;

    // Mã tiền tệ; mặc định là đồng Việt Nam.
    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "VND";

    // Số lần hệ thống đã thử lại giao dịch.
    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private Integer retryCount = 0;

    // Cho biết thông báo liên quan đến giao dịch đã được gửi hay chưa.
    @Column(name = "notification_sent", nullable = false)
    @Builder.Default
    private Boolean notificationSent = false;

    // Cho biết bản ghi thanh toán đang được sử dụng hay đã bị vô hiệu hóa.
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    // Mã giao dịch nội bộ hoặc mã dùng để đối chiếu.
    @Column(name = "transaction_id")
    private String transactionId;

    // Mã thanh toán do cổng thanh toán cấp.
    @Column(name = "gateway_payment_id")
    private String gatewayPaymentId;

    // Mã đơn hàng được tạo tại cổng thanh toán.
    @Column(name = "gateway_order_id")
    private String gatewayOrderId;

    // Chữ ký cổng thanh toán dùng để xác thực dữ liệu trả về.
    @Column(name = "gateway_signature", length = 500)
    private String gatewaySignature;

    // Nội dung mô tả giao dịch.
    @Column(columnDefinition = "TEXT")
    private String description;

    // Lý do giao dịch thất bại, nếu có.
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    // Thời điểm bắt đầu giao dịch.
    @CreationTimestamp
    @Column(name = "initiated_at", nullable = false)
    private LocalDateTime initiatedAt;

    // Thời điểm giao dịch hoàn tất.
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // Thời điểm bản ghi thanh toán được tạo.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime createdAt;

    // Thời điểm bản ghi thanh toán được cập nhật gần nhất.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime updatedAt;
}
