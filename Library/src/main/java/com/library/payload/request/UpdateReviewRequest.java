package com.library.payload.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Các nội dung người dùng có thể chỉnh sửa trong bài đánh giá hiện có. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateReviewRequest {

    // Số sao mới, từ 1 đến 5.
    @NotNull(message = "Bắt buộc phải đánh giá")
    @Min(value = 1, message = "Xếp hạng phải ít nhất là 1.")
    @Max(value = 5, message = "Điểm đánh giá không được vượt quá 5.")
    private Integer rating;

    // Nội dung nhận xét mới, nếu có.
    @Size(max = 2000, message = "Bài đánh giá không được vượt quá 2000 ký tự")
    private String reviewText;

    // Tiêu đề mới cho bài đánh giá, nếu có.
    @Size(max = 200, message = "Tiêu đề đánh giá không được vượt quá 200 ký tự")
    private String title;

    // Cho biết người dùng có muốn hiển thị đánh giá ẩn danh hay không.
    private Boolean anonymous;
}
