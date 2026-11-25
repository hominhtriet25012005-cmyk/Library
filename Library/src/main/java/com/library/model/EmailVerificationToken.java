package com.library.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Entity lưu mã xác minh email ở dạng băm cùng thời hạn và trạng thái sử dụng. */
@Entity
@Table(name = "email_verification_tokens", uniqueConstraints = @UniqueConstraint(
        name = "uq_email_verification_tokens_hash", columnNames = "token_hash"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationToken {

    // Mã bản ghi token, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản cần xác minh địa chỉ email.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Giá trị băm của token; không lưu token nguyên bản trong Database.
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    // Thời điểm token hết hiệu lực.
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    // Thời điểm token được dùng để xác minh; để trống nếu chưa dùng.
    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    // Thời điểm token bị thu hồi trước khi được dùng, nếu có.
    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    // Thời điểm tạo token.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
