package com.library.exception;

import com.library.controller.BookLoanController;
import com.library.payload.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Chuyển lỗi nghiệp vụ trong API mượn–trả thành phản hồi HTTP dễ hiểu. */
@RestControllerAdvice(assignableTypes = BookLoanController.class)
public class BookLoanExceptionHandler {

    /** Trả HTTP 400 cùng thông báo khi quy tắc mượn–trả hoặc gói thành viên không được đáp ứng. */
    @ExceptionHandler({BookException.class, SubscriptionException.class})
    public ResponseEntity<ApiResponse> businessError(Exception error) {
        return ResponseEntity.badRequest().body(new ApiResponse(error.getMessage(), false));
    }

    /** Trả HTTP 400 khi dữ liệu ngày hoặc tham số gửi cho API mượn–trả không hợp lệ. */
    @ExceptionHandler({IllegalArgumentException.class, java.time.DateTimeException.class})
    public ResponseEntity<ApiResponse> invalidInput(Exception error) {
        return ResponseEntity.badRequest().body(new ApiResponse("Yêu cầu mượn hoặc trả sách không hợp lệ.", false));
    }
}
