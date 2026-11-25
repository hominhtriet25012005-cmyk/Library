package com.library.exception;

import com.library.controller.BookReviewController;
import com.library.payload.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Chuyển lỗi đánh giá sách và lỗi phân quyền thành phản hồi HTTP. */
@RestControllerAdvice(assignableTypes = BookReviewController.class)
public class BookReviewExceptionHandler {
    /** Trả thông báo và mã HTTP được chỉ định trong lỗi nghiệp vụ đánh giá. */
    @ExceptionHandler(BookReviewException.class)
    public ResponseEntity<ApiResponse> businessError(BookReviewException error) {

        return ResponseEntity.status(error.getStatus())
                .body(new ApiResponse(error.getMessage(), false));
    }

    /** Trả HTTP 403 khi người gọi không có quyền thực hiện thao tác đánh giá. */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse> denied() {

        return ResponseEntity.status(403)
                .body(new ApiResponse("Bạn không có quyền thực hiện thao tác đánh giá này.", false));
    }
}
