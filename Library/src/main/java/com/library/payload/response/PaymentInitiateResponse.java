package com.library.payload.response;

import com.library.domain.PaymentGateway;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Thông tin giao dịch và đường dẫn cần thiết để người dùng tiếp tục thanh toán. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentInitiateResponse {

    // Mã giao dịch thanh toán trong hệ thống thư viện.
    private Long paymentId;

    // Mã đơn hàng gửi đến cổng thanh toán.
    private Long orderCode;

    // Mã liên kết thanh toán do cổng thanh toán cấp.
    private String paymentLinkId;

    // Dữ liệu VietQR để hiển thị mã QR chuyển khoản.
    private String qrCode;

    // Mã tiền tệ của khoản thanh toán.
    private String currency;

    // Trạng thái hiện tại của giao dịch.
    private com.library.domain.PaymentStatus status;

    // Cổng thanh toán xử lý giao dịch.
    private PaymentGateway gateway;

    // Mã giao dịch dùng để đối chiếu.
    private String transactionId;


    // Số tiền cần thanh toán.
    private Long amount;

    // Nội dung giao dịch hiển thị cho người dùng hoặc cổng thanh toán.
    private String description;

    // Đường dẫn mở trang thanh toán của cổng.
    private String checkoutUrl;

    // Thông báo kết quả khởi tạo giao dịch.
    private String message;

    // Cho biết yêu cầu khởi tạo giao dịch có thành công hay không.
    private Boolean success;
}
