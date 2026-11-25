package com.library.exception;

import com.library.payload.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** Bộ xử lý lỗi chung, chuyển các ngoại lệ Backend thành phản hồi HTTP thống nhất. */
@RestControllerAdvice
public class GlobalException {

    /** Trả HTTP 400 cho yêu cầu không hợp lệ, kèm mã lỗi nghiệp vụ. */
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiResponse> handleInvalidRequest(InvalidRequestException e) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse(e.getMessage(), false, e.getErrorCode()));
    }

    /** Trả HTTP 400 khi yêu cầu tạo gói thành viên có dữ liệu không được phép. */
    @ExceptionHandler(InvalidSubscriptionPlanCreationException.class)
    public ResponseEntity<ApiResponse> handleInvalidSubscriptionPlanCreation(
            InvalidSubscriptionPlanCreationException e) {
        return ResponseEntity.badRequest().body(new ApiResponse(
                e.getMessage(), false, InvalidSubscriptionPlanCreationException.ERROR_CODE));
    }

    /** Trả HTTP 404 khi không tìm thấy dữ liệu được yêu cầu. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleResourceNotFound(ResourceNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse(e.getMessage(), false, e.getErrorCode()));
    }

    /** Trả HTTP 409 khi thao tác xung đột với trạng thái hoặc quy tắc hiện tại. */
    @ExceptionHandler(BusinessConflictException.class)
    public ResponseEntity<ApiResponse> handleBusinessConflict(BusinessConflictException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponse(e.getMessage(), false, e.getErrorCode()));
    }

    /** Trả HTTP 409 và mã đơn thanh toán đang chờ để người dùng có thể tiếp tục xử lý. */
    @ExceptionHandler(PendingMembershipPaymentException.class)
    public ResponseEntity<?> handlePendingMembershipPayment(PendingMembershipPaymentException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of(
                "message", e.getMessage(), "status", false,
                "errorCode", e.getErrorCode(), "paymentId", e.getPaymentId()));
    }

    /** Trả HTTP 401 với thông báo chung khi thông tin đăng nhập không chính xác. */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse> handleInvalidCredentials(InvalidCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse(
                        InvalidCredentialsException.MESSAGE,
                        false,
                        InvalidCredentialsException.ERROR_CODE));
    }

    /** Trả HTTP 400 khi tham số phân trang không hợp lệ. */
    @ExceptionHandler(InvalidPaginationException.class)
    public ResponseEntity<ApiResponse> handleInvalidPagination(InvalidPaginationException e) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse(e.getMessage(), false, InvalidPaginationException.ERROR_CODE));
    }

    /** Trả thông báo phù hợp khi kiểu hoặc giá trị tham số truy vấn không đúng. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse> handleRequestParameterTypeMismatch(MethodArgumentTypeMismatchException e) {
        String parameter = e.getName();
        if ("page".equals(parameter)) {
            return ResponseEntity.badRequest().body(new ApiResponse(
                    "Số trang phải là số nguyên lớn hơn hoặc bằng 0.",
                    false,
                    InvalidPaginationException.ERROR_CODE));
        }
        if ("size".equals(parameter)) {
            return ResponseEntity.badRequest().body(new ApiResponse(
                    "Số dòng mỗi trang phải là số nguyên từ 1 đến 100.",
                    false,
                    InvalidPaginationException.ERROR_CODE));
        }
        return ResponseEntity.badRequest().body(new ApiResponse(
                "Tham số yêu cầu không hợp lệ.", false, "INVALID_REQUEST"));
    }

    /** Trả lỗi validation đầu tiên khi dữ liệu trong request không đạt các ràng buộc. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(org.springframework.context.support.DefaultMessageSourceResolvable::getDefaultMessage)
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse("Dữ liệu gửi lên không hợp lệ.");

        return ResponseEntity.badRequest().body(new ApiResponse(message, false));
    }

    /** Trả HTTP 400 cho lỗi nghiệp vụ liên quan đến tài khoản người dùng. */
    @ExceptionHandler(UserException.class)
    public ResponseEntity<ApiResponse> handleUserException(UserException e) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse(e.getMessage(), false));
    }

    /** Trả HTTP 400 cho lỗi nghiệp vụ liên quan đến chủ đề kinh sách. */
    @ExceptionHandler(GenreException.class)
    public ResponseEntity<ApiResponse> handleGenreException(GenreException e){

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse(e.getMessage(), false));
    }

    /** Trả HTTP 400 cho lỗi nghiệp vụ chung liên quan đến đầu sách. */
    @ExceptionHandler(BookException.class)
    public ResponseEntity<ApiResponse> handleBookException(BookException e) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse(e.getMessage(), false));
    }

    /** Trả HTTP 409 khi đầu sách còn được sử dụng và không thể thực hiện thao tác. */
    @ExceptionHandler(BookInUseException.class)
    public ResponseEntity<ApiResponse> handleBookInUseException(BookInUseException e) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponse(e.getMessage(), false));
    }

    /** Trả HTTP 409 cho dữ liệu vi phạm khóa duy nhất hoặc ràng buộc toàn vẹn trong Database. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        // Tìm nguyên nhân gốc để nhận diện tên ràng buộc Database bị vi phạm.
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        // Chuyển nguyên nhân gốc thành chữ thường để so sánh tên ràng buộc không phân biệt hoa/thường.
        String detail = cause == null || cause.getMessage() == null
                ? "" : cause.getMessage().toLowerCase(java.util.Locale.ROOT);
        // Chọn thông báo và mã lỗi tương ứng; trường hợp khác dùng thông báo xung đột chung.
        String message;
        String errorCode;
        if (detail.contains("uq_fines_book_loan_type")) {
            message = "Khoản phạt cùng loại đã tồn tại cho lượt mượn này.";
            errorCode = "FINE_ALREADY_EXISTS";
        } else if (detail.contains("uq_subscription_plans_plan_code")) {
            message = "Mã gói đã tồn tại.";
            errorCode = "SUBSCRIPTION_PLAN_CODE_EXISTS";
        } else {
            message = "Dữ liệu bị trùng hoặc vi phạm ràng buộc toàn vẹn.";
            errorCode = "DATA_INTEGRITY_CONFLICT";
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponse(message, false, errorCode));
    }

    /** Trả HTTP 400 khi tệp ảnh bìa không hợp lệ. */
    @ExceptionHandler(InvalidBookCoverException.class)
    public ResponseEntity<ApiResponse> handleInvalidBookCover(InvalidBookCoverException e) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse(e.getMessage(), false));
    }

    /** Trả HTTP 413 khi kích thước tệp ảnh tải lên vượt giới hạn. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse> handleUploadTooLarge(MaxUploadSizeExceededException e) {

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(new ApiResponse("Ảnh bìa không được lớn hơn 5 MB.", false));
    }
}
