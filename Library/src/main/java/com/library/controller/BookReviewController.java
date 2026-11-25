package com.library.controller;

import com.library.payload.dto.BookReviewDTO;
import com.library.payload.request.CreateReviewRequest;
import com.library.payload.request.UpdateReviewRequest;
import com.library.payload.response.ApiResponse;
import com.library.payload.response.PageResponse;
import com.library.service.BookReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/reviews")
public class BookReviewController {

    private final BookReviewService bookReviewService;

    // Quản trị viên tìm đánh giá theo người viết, đầu sách và trạng thái hiển thị.
    @GetMapping("/admin")
    public ResponseEntity<PageResponse<BookReviewDTO>> searchAdminReviews(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws Exception {

        return ResponseEntity.ok(bookReviewService.searchAdminReviews(userId, bookId, active, page, size));
    }

    // Quản trị viên ẩn một đánh giá khỏi phần công khai của đầu sách.
    @PostMapping("/admin/{reviewId}/hide")
    public ResponseEntity<BookReviewDTO> hideReview(@PathVariable Long reviewId) throws Exception {

        return ResponseEntity.ok(bookReviewService.hideReview(reviewId));
    }

    // Tạo đánh giá mới cho đầu sách theo tài khoản đang đăng nhập.
    @PostMapping
    public ResponseEntity<?> createReview(
            @Valid @RequestBody CreateReviewRequest request
    ) throws Exception {

        BookReviewDTO reviewDTO = bookReviewService.createReview(request);

        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(reviewDTO);
    }

    // Người viết cập nhật nội dung hoặc số sao của đánh giá của mình.
    @PutMapping("/{id}")
    public ResponseEntity<?> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReviewRequest request
    ) throws Exception {

        BookReviewDTO reviewDTO = bookReviewService.updateReview(id, request);

        return ResponseEntity.ok(reviewDTO);
    }

    // Người viết xóa đánh giá của mình khỏi hệ thống.
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReview(
            @PathVariable Long reviewId
    ) throws Exception {

        bookReviewService.deleteReview(reviewId);

        return ResponseEntity.ok(
                new ApiResponse(
                        "Đánh giá đã được xóa thành công",
                        true
                )
        );
    }

    // Lấy các đánh giá đang hiển thị của một đầu sách theo trang.
    @GetMapping("/book/{bookId}")
    public ResponseEntity<PageResponse<BookReviewDTO>> getReviewsByBook(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) throws Exception {

        PageResponse<BookReviewDTO> reviews = bookReviewService
                .getReviewsByBookId(
                        bookId,
                        page,
                        size
                );

        return ResponseEntity.ok(reviews);
    }
}
