package com.library.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Entity lưu mã dùng một lần để xác thực yêu cầu đặt lại mật khẩu. */
@Entity
@Table(name = "password_reset_tokens")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PasswordResetToken {

    // Mã bản ghi token, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Chuỗi token ngẫu nhiên gửi cho người dùng.
    @Column(nullable = false, unique = true, length = 255)
    private String token;

    // Tài khoản sở hữu token đặt lại mật khẩu.
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Thời điểm token hết hiệu lực.
    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    /** Cho biết token đã quá hạn hoặc không có thời điểm hết hạn hay chưa. */
    public boolean isExpired() {
        return expiryDate == null || !expiryDate.isAfter(LocalDateTime.now());
    }

}
