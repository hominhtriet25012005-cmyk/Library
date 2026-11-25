package com.library.payload.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Nội dung người dùng gửi khi tạo đánh giá cho một đầu sách. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateReviewRequest {

    // Mã đầu sách được đánh giá.
    @NotNull(message = "ID sách là bắt buộc")
    private Long bookId;

    // Số sao đánh giá, từ 1 đến 5.
    @NotNull(message = "Bắt buộc phải đánh giá")
    @Min(value = 1, message = "Phải có ít nhất 1 đánh giá (bắt buộc)")
    @Max(value = 5, message = "Điểm đánh giá không được vượt quá 5.")
    private Integer rating;

    // Nội dung nhận xét, nếu người dùng muốn ghi thêm.
    @Size(max = 2000, message = "Bài đánh giá không được vượt quá 2000 ký tự")
    private String reviewText;

    // Tiêu đề ngắn cho bài đánh giá, nếu có.
    @Size(max = 200, message = "Tiêu đề đánh giá không được vượt quá 200 ký tự")
    private String title;

    // Cho biết người dùng có muốn ẩn tên khi hiển thị đánh giá hay không.
    private Boolean anonymous;
}
