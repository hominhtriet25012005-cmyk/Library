package com.library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** Entity lưu cấu hình các gói thành viên trong bảng subscription_plans. */
@Entity
@Table(name = "subscription_plans")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionPlan {

    // Mã cấu hình gói, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã định danh duy nhất của gói.
    @Column(nullable = false, unique = true, length = 100)
    private String planCode;

    // Tên gói hiển thị; mỗi tên chỉ được dùng cho một gói.
    @Column(name = "title", nullable = false, unique = true, length = 150)
    private String name;


    // Mô tả quyền lợi hoặc nội dung gói.
    @Column(length = 500)
    private String description;

    // Thời hạn gói tính bằng ngày.
    @Column(name = "duration_in_days", nullable = false)
    @NotNull(message = "Thời hạn gói là bắt buộc")
    @Positive(message = "Thời hạn gói phải lớn hơn 0")
    private Integer durationDays;

    // Giá gói thành viên.
    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Giá gói là bắt buộc")
    @Positive(message = "Giá gói phải lớn hơn 0")
    private java.math.BigDecimal price;

    // Mã tiền tệ của giá; cấu hình hiện hỗ trợ VND.
    @Column(nullable = false, length = 3)
    @Builder.Default
    @NotNull(message = "Tiền tệ của gói là bắt buộc")
    @Pattern(regexp = "VND", message = "Tiền tệ của gói thành viên chỉ hỗ trợ VND")
    private String currency = "VND";

    // Số sách tối đa thành viên được mượn cùng lúc.
    @Column(nullable = false)
    @NotNull(message = "Số sách tối đa là bắt buộc")
    @Positive(message = "Số sách tối đa phải lớn hơn 0")
    private Integer maxBooksAllowed;

    // Số ngày tối đa được mượn mỗi cuốn sách.
    @Column(nullable = false)
    @NotNull(message = "Số ngày mượn tối đa là bắt buộc")
    @Positive(message = "Số ngày mượn tối đa phải lớn hơn 0")
    private Integer maxDaysPerBook;

    // Thứ tự hiển thị của gói trên website.
    @Column(nullable = false)
    @Builder.Default
    private Integer displayOrder=0;

    // Cho biết gói có đang được mở để đăng ký hay không.
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean isActive=true;

    // Cho biết gói có được đánh dấu nổi bật hay không.
    @Column(nullable = false)
    @Builder.Default
    private Boolean isFeatured=false;

    // Nhãn ngắn hiển thị trên thẻ gói, nếu có.
    @Column(length = 255)
    private String badgeText;

    // Ghi chú nội bộ dành cho Admin.
    @Column(length = 255)
    private String adminNotes;

    // Thời điểm cấu hình gói được tạo.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm cấu hình gói được cập nhật gần nhất.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Tài khoản tạo cấu hình gói.
    @Column(length = 150)
    private String createdBy;

    // Tài khoản cập nhật cấu hình gói gần nhất.
    @Column(length = 150)
    private String updatedBy;
}
