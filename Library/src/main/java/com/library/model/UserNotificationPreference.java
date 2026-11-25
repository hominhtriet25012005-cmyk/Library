package com.library.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** Entity lưu các lựa chọn nhận email của từng tài khoản. */
@Entity
@Table(name = "user_notification_preferences")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserNotificationPreference {

    // Mã tài khoản; đồng thời là khóa chính của bản ghi cài đặt.
    @Id
    @Column(name = "user_id")
    private Long userId;

    // Tài khoản sở hữu các lựa chọn thông báo; mỗi tài khoản có một bản ghi.
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Có gửi email nhắc trước hạn trả sách hay không.
    @Column(name = "email_due_reminder", nullable = false)
    @Builder.Default
    private Boolean emailDueReminder = true;

    // Có gửi email cảnh báo sách quá hạn hay không.
    @Column(name = "email_overdue_alert", nullable = false)
    @Builder.Default
    private Boolean emailOverdueAlert = true;

    // Có gửi email cập nhật tình trạng đặt giữ sách hay không.
    @Column(name = "email_reservation_updates", nullable = false)
    @Builder.Default
    private Boolean emailReservationUpdates = true;

    // Có gửi email cập nhật gói thành viên hay không.
    @Column(name = "email_membership_updates", nullable = false)
    @Builder.Default
    private Boolean emailMembershipUpdates = true;

    // Có gửi email thông báo chung từ thư viện hay không.
    @Column(name = "email_general_announcements", nullable = false)
    @Builder.Default
    private Boolean emailGeneralAnnouncements = true;

    // Có gửi email thông báo yêu cầu trả sách đến Admin hay không.
    @Column(name = "email_admin_return_requests", nullable = false)
    @Builder.Default
    private Boolean emailAdminReturnRequests = true;

    // Thời điểm bản ghi cài đặt được tạo.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm cài đặt được cập nhật gần nhất.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
