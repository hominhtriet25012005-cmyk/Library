package com.library.payload.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/** Dữ liệu gói thành viên do Admin cấu hình và hiển thị cho người dùng lựa chọn. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionPlanDTO {

    // Mã bản ghi gói thành viên.
    private Long id;

    // Mã định danh duy nhất của gói, dùng trong API hoặc cấu hình.
    @NotBlank(message = "Mã gói thành viên là bắt buộc")
    @Size(max = 100, message = "Mã gói không được vượt quá 100 ký tự")
    private String planCode;

    // Tên gói hiển thị trên website.
    @NotBlank(message = "Tên gói thành viên là bắt buộc")
    @Size(max = 100, message = "Tên gói không được vượt quá 100 ký tự")
    private String name;

    // Mô tả quyền lợi hoặc nội dung của gói.
    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự")
    private String description;

    // Thời hạn gói tính bằng ngày.
    @NotNull(message = "Thời hạn gói là bắt buộc")
    @Positive(message = "Thời hạn gói phải lớn hơn 0")
    private Integer durationDays;

    // Giá người dùng phải thanh toán để đăng ký gói.
    @NotNull(message = "Giá gói là bắt buộc")
    @Positive(message = "Giá gói phải lớn hơn 0")
    @jakarta.validation.constraints.Digits(integer = 8, fraction = 2)
    private java.math.BigDecimal price;

    // Mã tiền tệ của giá; hệ thống hiện chỉ chấp nhận VND.
    @Pattern(regexp = "(?i)^\\s*(VND)?\\s*$", message = "Tiền tệ của gói thành viên chỉ hỗ trợ VND")
    private String currency;

    // Số sách tối đa người dùng được mượn cùng lúc theo gói.
    @NotNull(message = "Số sách tối đa là bắt buộc")
    @Positive(message = "Số sách tối đa phải lớn hơn 0")
    private Integer maxBooksAllowed;

    // Số ngày tối đa người dùng được mượn mỗi cuốn theo gói.
    @NotNull(message = "Số ngày mượn tối đa là bắt buộc")
    @Positive(message = "Số ngày mượn tối đa phải lớn hơn 0")
    private Integer maxDaysPerBook;

    // Vị trí gói trong danh sách hiển thị.
    private Integer displayOrder;

    // Cho biết gói có đang được mở để đăng ký hay không.
    private Boolean isActive;

    // Cho biết gói có được đánh dấu nổi bật trên giao diện hay không.
    private Boolean isFeatured;

    // Nhãn ngắn gắn trên thẻ gói, nếu có.
    @Size(max = 255, message = "Nhãn gói không được vượt quá 255 ký tự")
    private String badgeText;

    // Ghi chú nội bộ dành cho Admin.
    @Size(max = 255, message = "Ghi chú quản trị không được vượt quá 255 ký tự")
    private String adminNotes;

    // Thời điểm cấu hình gói được tạo.
    private LocalDateTime createdAt;

    // Thời điểm cấu hình gói được cập nhật gần nhất.
    private LocalDateTime updatedAt;

    // Tài khoản đã tạo cấu hình gói.
    private String createdBy;

    // Tài khoản cập nhật cấu hình gần nhất.
    private String updatedBy;
}
