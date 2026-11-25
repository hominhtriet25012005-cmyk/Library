package com.library.service;

import com.library.payload.dto.BookReviewDTO;
import com.library.payload.request.CreateReviewRequest;
import com.library.payload.request.UpdateReviewRequest;
import com.library.payload.response.PageResponse;

public interface BookReviewService {

    // Tạo đánh giá sách cho người dùng hiện tại.
    BookReviewDTO createReview(CreateReviewRequest createReviewRequest) throws Exception;

    // Cập nhật nội dung đánh giá của người dùng hiện tại.
    BookReviewDTO updateReview(Long reviewId, UpdateReviewRequest request) throws Exception;

    // Xóa đánh giá do chính người dùng hiện tại tạo.
    void deleteReview(Long reviewId) throws Exception;

    // Lấy các đánh giá đang hiển thị của một đầu sách theo trang.
    PageResponse<BookReviewDTO> getReviewsByBookId(Long id, int page, int size) throws Exception;

    // Tìm đánh giá trong màn hình quản trị theo tài khoản, sách, trạng thái và phân trang.
    PageResponse<BookReviewDTO> searchAdminReviews(Long userId, Long bookId, Boolean active,
                                                    int page, int size) throws Exception;

    // Admin ẩn đánh giá khỏi giao diện công khai nhưng giữ lại dữ liệu.
    BookReviewDTO hideReview(Long reviewId) throws Exception;
}
