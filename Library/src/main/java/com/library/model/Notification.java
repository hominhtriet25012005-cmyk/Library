package com.library.model;

import com.library.domain.NotificationEventType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
import java.time.LocalDateTime;

/** Entity lưu thông báo trong ứng dụng, gắn với người nhận và sự kiện liên quan. */
@Entity
@Table(name = "notifications", uniqueConstraints = @UniqueConstraint(
        name = "uq_notifications_deduplication_key", columnNames = "deduplication_key"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    // Mã thông báo, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản nhận thông báo.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_user_id", nullable = false)
    private User recipient;

    // Tài khoản tạo thông báo, nếu được tạo bởi một người dùng hoặc Admin.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    // Loại sự kiện nghiệp vụ tạo ra thông báo.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(name = "event_type", nullable = false, length = 50)
    private NotificationEventType eventType;

    // Tiêu đề hiển thị.
    @Column(nullable = false, length = 200)
    private String title;

    // Nội dung chi tiết thông báo.
    @Column(nullable = false, length = 2000)
    private String message;

    // Đường dẫn nội bộ người dùng có thể mở từ thông báo.
    @Column(name = "action_url", length = 500)
    private String actionUrl;

    // Loại bản ghi nghiệp vụ có liên quan, nếu có.
    @Column(name = "source_type", length = 50)
    private String sourceType;

    // Mã bản ghi nghiệp vụ có liên quan.
    @Column(name = "source_id")
    private Long sourceId;

    // Khóa nhóm để liên kết các thông báo được tạo trong cùng một lượt gửi.
    @Column(name = "batch_key", length = 191)
    private String batchKey;

    // Khóa ngăn tạo trùng thông báo cho cùng sự kiện và người nhận.
    @Column(name = "deduplication_key", nullable = false, length = 191)
    private String deduplicationKey;

    // Thời điểm người nhận đọc thông báo; để trống nếu chưa đọc.
    @Column(name = "read_at")
    private LocalDateTime readAt;

    // Thời điểm tạo thông báo.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
