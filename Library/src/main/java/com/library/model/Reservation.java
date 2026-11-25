package com.library.model;

import com.library.domain.ReservationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.LocalDateTime;

/** Entity lưu yêu cầu đặt giữ sách và vị trí của yêu cầu trong hàng chờ. */
@Entity
@Table(name = "reservations")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Reservation {

    // Mã yêu cầu đặt giữ, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản gửi yêu cầu đặt giữ.
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Đầu sách người dùng muốn đặt giữ.
    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // Trạng thái hiện tại của yêu cầu đặt giữ.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.PENDING;

    // Thời điểm người dùng gửi yêu cầu.
    @Column(name = "reserved_at", nullable = false)
    private LocalDateTime reservedAt;

    // Thời điểm sách sẵn sàng để người dùng đến nhận.
    @Column(name = "available_at")
    private LocalDateTime availableAt;

    // Hạn cuối người dùng được đến nhận sách.
    @Column(name = "available_until")
    private LocalDateTime availableUntil;

    // Thời điểm yêu cầu được hoàn tất bằng việc tạo lượt mượn.
    @Column(name = "fulfilled_at")
    private LocalDateTime fulfilledAt;

    /** Thời điểm yêu cầu bị hủy hoặc hết hạn. */
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    /** Vị trí của yêu cầu trong hàng chờ của đầu sách. */
    @Column(name = "queue_position")
    private Integer queuePosition;

    /** Cho biết thông báo sách sẵn sàng đã được gửi hay chưa. */
    @Column(name = "notification_sent", nullable = false)
    @Builder.Default
    private Boolean notificationSent = false;

    /** Ghi chú bổ sung hoặc lý do hủy yêu cầu. */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /** Thời điểm tạo bản ghi đặt giữ. */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime createdAt;

    /** Thời điểm bản ghi đặt giữ được cập nhật gần nhất. */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime updatedAt;

    /** Cho biết yêu cầu đang ở trạng thái có thể bị người dùng hủy hay không. */
    public boolean canBeCancelled() {
        return status == ReservationStatus.PENDING
                || status == ReservationStatus.AVAILABLE;
    }

    /** Kiểm tra yêu cầu đã có sách nhưng quá hạn nhận hay chưa. */
    public boolean hasExpired() {
        return status == ReservationStatus.AVAILABLE
                && availableUntil != null
                && !LocalDateTime.now().isBefore(availableUntil);
    }
}
