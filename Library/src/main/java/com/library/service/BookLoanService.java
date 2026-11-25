package com.library.service;

import com.library.domain.BookLoanStatus;
import com.library.payload.dto.BookLoanDTO;
import com.library.payload.request.*;
import com.library.payload.response.PageResponse;
import com.library.payload.response.CheckinFinePreviewResponse;

public interface BookLoanService {

    // Tạo lượt mượn cho tài khoản đang đăng nhập.
    BookLoanDTO checkoutBook(CheckoutRequest checkoutRequest) throws Exception;

    // Tạo lượt mượn thay mặt cho người dùng được chỉ định.
    BookLoanDTO checkoutBookForUser(Long userId, CheckoutRequest checkoutRequest) throws Exception;

    // Giao sách cho người dùng từ một lượt đặt giữ đang đến lượt nhận.
    BookLoanDTO checkoutReservedBookForUser(Long userId, CheckoutRequest checkoutRequest) throws Exception;

    // Admin ghi nhận sách trả về và chốt tình trạng sách cùng các khoản phạt nếu có.
    BookLoanDTO checkinBook(CheckinRequest checkinRequest) throws Exception;

    // Tính trước tiền phạt khi nhận sách để Admin xem trước khi chốt trả.
    CheckinFinePreviewResponse previewCheckinFines(CheckinRequest checkinRequest) throws Exception;

    // Gửi yêu cầu trả sách để Admin tiếp nhận và kiểm tra.
    BookLoanDTO requestReturn(Long bookLoanId, ReturnBookRequest request) throws Exception;

    // Gia hạn lượt mượn nếu đáp ứng điều kiện của lượt mượn và gói thành viên.
    BookLoanDTO renewCheckout(RenewRequest renewalRequest) throws Exception;

    // Lấy lịch sử mượn của người dùng hiện tại theo trạng thái và phân trang.
    PageResponse<BookLoanDTO> getMyBookLoans(BookLoanStatus status,
                                             int page, int size) throws Exception;

    // Tìm các lượt mượn trong màn hình quản trị theo bộ lọc và phân trang.
    PageResponse<BookLoanDTO> getBookLoans(BookLoanSearchRequest request);

    // Lấy các yêu cầu trả sách đang chờ Admin xác nhận.
    PageResponse<BookLoanDTO> getPendingReturnRequests(int page, int size) throws Exception;

    // Cập nhật trạng thái các lượt mượn đã quá hạn; Admin có thể gọi thao tác dự phòng này.
    int updateOverdueBookLoan();
}
