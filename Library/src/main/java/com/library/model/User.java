package com.library.model;

import com.library.domain.UserRole;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import org.hibernate.annotations.JdbcTypeCode;
import java.sql.Types;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** Entity lưu tài khoản người dùng và quản trị viên trong bảng users. */
@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    // Mã tài khoản, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Địa chỉ email đăng nhập; bắt buộc và không trùng giữa các tài khoản.
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    // Họ và tên hiển thị của người dùng.
    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    // Vai trò được lưu theo tên enum, ví dụ ROLE_USER hoặc ROLE_ADMIN.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(Types.VARCHAR)
    @Column(nullable = false, length = 20)
    private UserRole role;

    // Mật khẩu đã được mã hóa trước khi lưu; không trả về trong JSON.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 255)
    private String password;

    // Số điện thoại liên hệ, nếu người dùng cung cấp.
    @Column(name = "phone", length = 30)
    private String phone;

    // Đường dẫn ảnh hồ sơ của người dùng.
    @Column(name = "profile_image", length = 500)
    private String profileImage;

    // Trạng thái xác minh email; mặc định là chưa xác minh.
    @Column(nullable = false)
    @Builder.Default
    private Boolean verified = false;

    // Thời điểm đăng nhập gần nhất.
    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    // Thời điểm tạo tài khoản; Hibernate tự gán khi thêm mới.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm tài khoản được cập nhật gần nhất; Hibernate tự cập nhật.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;



}
