package com.library.exception;

import com.library.controller.ReservationController;
import com.library.payload.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Chuyển lỗi đặt giữ sách và lỗi phân quyền thành phản hồi HTTP cho API đặt giữ. */
@RestControllerAdvice(assignableTypes = ReservationController.class)
public class ReservationExceptionHandler {

    /** Trả HTTP 400 cùng thông báo khi quy tắc đặt giữ hoặc gói thành viên không được đáp ứng. */
    @ExceptionHandler({ReservationException.class,
                       BookException.class,
                       SubscriptionException.class})
    public ResponseEntity<ApiResponse> businessError(Exception error) {

        return ResponseEntity.badRequest().body(new ApiResponse(error.getMessage(), false));
    }

    /** Trả HTTP 403 khi người gọi không có quyền tạo hoặc xử lý yêu cầu đặt giữ. */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse> denied() {

        return ResponseEntity.status(403).body(new ApiResponse("Bạn không có quyền thực hiện thao tác đặt giữ này.", false));
    }

    /** Trả HTTP 400 khi tham số gửi cho thao tác đặt giữ không hợp lệ. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse> invalidRequest() {

        return ResponseEntity.badRequest().body(new ApiResponse("Yêu cầu đặt giữ không hợp lệ.", false));
    }
}
