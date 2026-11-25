package com.library.model;

import com.library.domain.EmailOutboxStatus;
import com.library.domain.NotificationEventType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Types;
import java.time.LocalDateTime;

/** Entity lưu email chờ gửi và lịch sử thử gửi trong bảng email_outbox. */
@Entity
@Table(name = "email_outbox", uniqueConstraints = @UniqueConstraint(
        name = "uq_email_outbox_deduplication_key", columnNames = "deduplication_key"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailOutbox {

    // Mã email trong hàng đợi, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Người nhận email.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_user_id", nullable = false)
    private User recipient;

    // Thông báo trong website liên quan đến email, nếu có.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id")
    private Notification notification;

    // Loại sự kiện nghiệp vụ làm phát sinh email.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(name = "event_type", nullable = false, length = 50)
    private NotificationEventType eventType;

    // Địa chỉ email nhận thư tại thời điểm tạo bản ghi.
    @Column(name = "recipient_email", nullable = false, length = 255)
    private String recipientEmail;

    // Tiêu đề email.
    @Column(nullable = false, length = 255)
    private String subject;

    // Nội dung email dạng HTML.
    @Column(name = "body_html", nullable = false, columnDefinition = "LONGTEXT")
    private String bodyHtml;

    // Trạng thái gửi: đang chờ, đã gửi hoặc thất bại theo các giá trị của EmailOutboxStatus.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EmailOutboxStatus status = EmailOutboxStatus.PENDING;

    // Số lần hệ thống đã thử gửi email.
    @Column(name = "attempt_count", nullable = false)
    @Builder.Default
    private Integer attemptCount = 0;

    // Số lần gửi tối đa trước khi dừng thử lại.
    @Column(name = "max_attempts", nullable = false)
    @Builder.Default
    private Integer maxAttempts = 4;

    // Thời điểm sớm nhất hệ thống được thử gửi email tiếp theo.
    @Column(name = "next_attempt_at", nullable = false)
    private LocalDateTime nextAttemptAt;

    // Thời điểm worker khóa bản ghi để xử lý.
    @Column(name = "locked_at")
    private LocalDateTime lockedAt;

    // Tên worker đang giữ bản ghi email.
    @Column(name = "locked_by", length = 100)
    private String lockedBy;

    // Thời điểm thử gửi gần nhất.
    @Column(name = "last_attempt_at")
    private LocalDateTime lastAttemptAt;

    // Thời điểm gửi email thành công.
    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    // Nội dung lỗi của lần gửi gần nhất, nếu có.
    @Column(name = "last_error", length = 1000)
    private String lastError;

    // Khóa chống tạo/gửi trùng email cho cùng một sự kiện.
    @Column(name = "deduplication_key", nullable = false, length = 191)
    private String deduplicationKey;

    // Thời điểm bản ghi email được tạo.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm bản ghi email được cập nhật gần nhất.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
