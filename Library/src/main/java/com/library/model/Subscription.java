package com.library.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Entity lưu lần đăng ký gói thành viên của một tài khoản trong bảng subscriptions. */
@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Subscription {

    // Mã đăng ký thành viên, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản đăng ký gói.
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Cấu hình gói thành viên được đăng ký.
    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    // Tên gói được lưu tại thời điểm đăng ký để giữ lại thông tin lịch sử.
    @Column(name = "plan_name", length = 255)
    private String planName;

    // Mã gói được lưu tại thời điểm đăng ký.
    @Column(name = "plan_code", length = 100)
    private String planCode;

    // Giá đã ghi nhận cho lần đăng ký này, tính bằng đồng.
    @Column(nullable = false)
    private Long price;

    // Mã tiền tệ của giá đăng ký.
    @Column(nullable = false, length = 3)
    private String currency;

    // Số sách tối đa được mượn theo gói tại thời điểm đăng ký.
    @Column(name = "max_books_allowed", nullable = false)
    private Integer maxBooksAllowed;

    // Số ngày tối đa được mượn mỗi cuốn theo gói tại thời điểm đăng ký.
    @Column(name = "max_days_per_book", nullable = false)
    private Integer maxDaysPerBook;

    // Ngày bắt đầu hiệu lực của gói.
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    // Ngày cuối cùng gói còn hiệu lực.
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    // Cờ cho biết lần đăng ký có đang được kích hoạt hay không.
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Cho biết đăng ký có bật tự động gia hạn hay không.
    @Column(name = "auto_renew", nullable = false)
    @Builder.Default
    private Boolean autoRenew = false;

    // Thời điểm đăng ký bị hủy, nếu đã hủy.
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    // Lý do hủy đăng ký, nếu có.
    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    // Ghi chú bổ sung về đăng ký.
    @Column(columnDefinition = "TEXT")
    private String notes;

    // Thời điểm tạo đăng ký.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime createdAt;

    // Thời điểm đăng ký được cập nhật gần nhất.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime updatedAt;

    /** Kiểm tra đăng ký có đang bật và còn trong khoảng ngày hiệu lực hay không. */
    public boolean isValid() {
        if (!isActive) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    /** Kiểm tra ngày hiện tại đã sau ngày kết thúc gói hay chưa. */
    public boolean isExpired() {
        return LocalDate.now().isAfter(endDate);
    }

    /** Tính số ngày còn lại đến hết hạn; trả về 0 nếu gói đã hết hạn. */
    public long getDaysRemaining() {
        if (isExpired()) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), endDate);
    }

    /** Tính ngày kết thúc dựa trên ngày bắt đầu và thời hạn của cấu hình gói. */
    public void calculateEndDate() {
        if (plan != null && startDate != null) {
            this.endDate = startDate.plusDays(plan.getDurationDays());
        }
    }

    /** Sao chép thông tin gói vào đăng ký và khởi tạo ngày hiệu lực, giá cùng quyền lợi. */
    public void initializeFromPlan() {
        if (plan != null) {
            this.planName = plan.getName();
            this.planCode = plan.getPlanCode();
            if (!"VND".equals(plan.getCurrency()) || plan.getPrice() == null) {
                throw new IllegalArgumentException("Membership requires a VND price");
            }
            try {
                this.price = plan.getPrice().longValueExact();
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("Price must be whole VND within the supported range");
            }
            if (this.price <= 0) {
                throw new IllegalArgumentException("Price must be positive");
            }
            this.currency = "VND";
            this.maxBooksAllowed = plan.getMaxBooksAllowed();
            this.maxDaysPerBook = plan.getMaxDaysPerBook();
            if (startDate == null) {
                this.startDate = LocalDate.now();
            }
            calculateEndDate();
        }
    }
}
