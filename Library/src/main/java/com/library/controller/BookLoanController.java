package com.library.controller;

import com.library.domain.BookLoanStatus;
import com.library.payload.dto.BookLoanDTO;
import com.library.payload.request.BookLoanSearchRequest;
import com.library.payload.request.CheckinRequest;
import com.library.payload.request.CheckoutRequest;
import com.library.payload.request.RenewRequest;
import com.library.payload.request.ReturnBookRequest;
import com.library.payload.response.ApiResponse;
import com.library.payload.response.PageResponse;
import com.library.payload.response.CheckinFinePreviewResponse;
import com.library.service.BookLoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/book-loans")
public class BookLoanController {

    private final BookLoanService bookLoanService;

    // Đường dẫn mượn trực tiếp cũ đã ngừng; bạn đọc gửi yêu cầu qua chức năng đặt giữ sách.
    @PostMapping("/checkout")
    public ResponseEntity<?> checkoutBook(

            @Valid @RequestBody CheckoutRequest checkoutRequest) throws Exception {
        return ResponseEntity.status(HttpStatus.GONE).body(new ApiResponse(
                "Đăng ký mượn qua /api/reservations; lượt mượn bắt đầu khi ADMIN giao sách.", false));
    }

    // Đường dẫn cấp sách trực tiếp cũ đã ngừng; quản trị viên xác nhận giao sách qua yêu cầu đặt giữ.
    @PostMapping("/checkout/user/{userId}")
    public ResponseEntity<?> checkoutBookForUser(

            @PathVariable Long userId,
            @Valid @RequestBody CheckoutRequest checkoutRequest) throws Exception {

        return ResponseEntity.status(HttpStatus.GONE).body(new ApiResponse(
                "ADMIN xác nhận giao sách qua /api/reservations/{id}/fulfill.", false));
    }

    // Quản trị viên ghi nhận sách được trả và cập nhật tình trạng sách, tiền phạt nếu có.
    @PostMapping("/checkin")
    public ResponseEntity<?> checkin(

            @Valid @RequestBody CheckinRequest checkinRequest) throws Exception {
        BookLoanDTO bookLoan = bookLoanService
                .checkinBook(checkinRequest);

        return new ResponseEntity<>(bookLoan, HttpStatus.OK);
    }

    // Xem trước tiền phạt có thể phát sinh trước khi quản trị viên xác nhận nhận sách.
    @PostMapping("/admin/checkin-preview")
    public ResponseEntity<CheckinFinePreviewResponse> previewCheckinFines(
            @Valid @RequestBody CheckinRequest checkinRequest) throws Exception {
        return ResponseEntity.ok(bookLoanService.previewCheckinFines(checkinRequest));
    }

    // Gia hạn một lượt mượn theo yêu cầu và điều kiện gói thành viên.
    @PostMapping("/renew")
    public ResponseEntity<?> renew(

            @Valid @RequestBody RenewRequest renewalRequest) throws Exception {

        BookLoanDTO bookLoan = bookLoanService
                .renewCheckout(renewalRequest);

        return new ResponseEntity<>(bookLoan, HttpStatus.OK);
    }

    // Bạn đọc gửi yêu cầu trả cho lượt mượn đang đứng tên mình.
    @PostMapping("/{id}/return-request")
    public ResponseEntity<?> requestReturn(
            @PathVariable Long id,
            @Valid @RequestBody ReturnBookRequest request) throws Exception {
        return ResponseEntity.ok(bookLoanService.requestReturn(id, request));
    }

    // Lấy các lượt mượn của tài khoản đang đăng nhập, có thể lọc theo trạng thái.
    @GetMapping("/my")
    public ResponseEntity<?> getMyBookLoans(
            @RequestParam(required = false) BookLoanStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) throws Exception {

        PageResponse<BookLoanDTO> bookLoans = bookLoanService
                .getMyBookLoans(status, page, size);

        return ResponseEntity.ok(bookLoans);
    }

    // Quản trị viên tìm kiếm và lọc danh sách lượt mượn.
    @PostMapping("/search")
    public ResponseEntity<?> getAllBookLoans(
            @jakarta.validation.Valid @RequestBody BookLoanSearchRequest searchRequest) throws Exception {

        PageResponse<BookLoanDTO> bookLoans = bookLoanService
                .getBookLoans(searchRequest);

        return ResponseEntity.ok(bookLoans);
    }

    // Chạy cập nhật trạng thái cho các lượt mượn đã quá hạn.
    @PostMapping("/admin/update-overdue")
    public ResponseEntity<?> updateOverdueBookLoans() {
        int updateCount = bookLoanService.updateOverdueBookLoan();
        return ResponseEntity.ok(new ApiResponse(
                "Đã cập nhật " + updateCount + " lượt mượn quá hạn.", true));
    }


    // Quản trị viên xem danh sách yêu cầu trả đang chờ xác nhận.
    @GetMapping("/admin/return-requests")
    public ResponseEntity<?> getPendingReturnRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) throws Exception {
        return ResponseEntity.ok(bookLoanService.getPendingReturnRequests(page, size));
    }
}
