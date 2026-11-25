package com.library.payload.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dữ liệu một gói thành viên đã được người dùng đăng ký. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionDTO {

    // Mã đăng ký gói thành viên.
    private Long id;

    // Mã tài khoản đã đăng ký gói.
    @NotNull(message = "ID người dùng là bắt buộc.")
    private Long userId;

    // Tên người đăng ký.
    private String userName;

    // Email người đăng ký.
    private String userEmail;

    // Mã gói thành viên được đăng ký.
    @NotNull(message = "ID gói đăng ký là bắt buộc.")
    private Long planId;

    // Tên gói thành viên tại thời điểm đăng ký.
    private String planName;

    // Mã định danh của gói thành viên.
    private String planCode;

    // Giá gói được ghi nhận cho lần đăng ký này.
    private Long price;

    // Mã tiền tệ của giá gói.
    private String currency;

    // Ngày bắt đầu hiệu lực của gói.
    private LocalDate startDate;

    // Ngày kết thúc hiệu lực của gói.
    private LocalDate endDate;

    // Cho biết đăng ký gói có đang hiệu lực hay không.
    private Boolean isActive;

    // Số sách tối đa người dùng được mượn theo gói.
    private Integer maxBooksAllowed;

    // Số ngày tối đa được mượn mỗi cuốn theo gói.
    private Integer maxDaysPerBook;

    // Cho biết gói có bật tự động gia hạn hay không.
    private Boolean autoRenew;

    // Thời điểm người dùng hủy đăng ký, nếu đã hủy.
    private LocalDateTime cancelledAt;

    // Lý do hủy đăng ký, nếu có.
    private String cancellationReason;

    // Ghi chú về đăng ký gói.
    private String notes;

    // Số ngày còn lại đến khi gói hết hạn; đây là giá trị tính toán.
    private Long daysRemaining;

    // Cho biết đăng ký hiện đáp ứng điều kiện sử dụng hay không.
    private Boolean isValid;

    // Cho biết gói đã hết hạn hay chưa.
    private Boolean isExpired;

    // Thời điểm đăng ký được tạo.
    private LocalDateTime createdAt;

    // Thời điểm đăng ký được cập nhật gần nhất.
    private LocalDateTime updatedAt;
}
