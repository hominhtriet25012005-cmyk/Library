package com.library.payload.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

/** Dữ liệu đánh giá sách dùng trong phản hồi công khai và màn hình quản trị. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookReviewDTO {

    // Mã đánh giá.
    private Long id;

    // Mã tài khoản đã viết đánh giá.
    @NotNull(message = "ID người dùng là bắt buộc")
    private Long userId;

    // Tên người viết; có thể được ẩn khi đánh giá ở chế độ ẩn danh.
    private String userName;

    // Cho biết người viết có chọn ẩn danh hay không.
    private Boolean anonymous;

    // Cho biết đánh giá có thuộc về người đang đăng nhập hay không.
    private Boolean ownedByCurrentUser;

    // Mã đầu sách được đánh giá.
    @NotNull(message = "ID sách là bắt buộc")
    private Long bookId;

    // Tên đầu sách được đánh giá.
    private String bookTitle;

    // Số sao người dùng chấm, từ 1 đến 5.
    @NotNull(message = "Bắt buộc phải đánh giá")
    @Min(value = 1, message = "Xếp hạng phải ít nhất là 1.")
    @Max(value = 5, message = "Điểm đánh giá không được vượt quá 5.")
    private Integer rating;

    // Nội dung nhận xét của người dùng.
    @Size(max = 2000, message = "Bài đánh giá không được vượt quá 2000 ký tự")
    private String reviewText;

    // Tiêu đề ngắn của bài đánh giá, nếu có.
    @Size(max = 200, message = "Tiêu đề đánh giá không được vượt quá 200 ký tự")
    private String title;

    // Cho biết đánh giá có đang được hiển thị hay đã bị Admin ẩn.
    private Boolean isActive;

    // Thời điểm tạo đánh giá.
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    // Thời điểm đánh giá được chỉnh sửa gần nhất.
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
