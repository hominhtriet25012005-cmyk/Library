package com.library.payload.dto;

import com.library.domain.PaymentGateway;
import com.library.domain.PaymentStatus;
import com.library.domain.PaymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;

/** Dữ liệu giao dịch thanh toán, gồm khoản cần thu và kết quả từ cổng thanh toán. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDTO {

    // Mã giao dịch thanh toán trong hệ thống.
    private Long id;

    // Mã tài khoản thực hiện thanh toán.
    @NotNull(message = "ID người dùng là bắt buộc.")
    private Long userId;

    // Tên người thanh toán, thường được bổ sung trong dữ liệu phản hồi.
    private String userName;

    // Email người thanh toán.
    private String userEmail;

    // Mã lượt mượn liên quan; có giá trị khi thanh toán khoản phạt.
    private Long bookLoanId;

    // Mã khoản phạt được thanh toán; có giá trị khi thanh toán khoản phạt.
    private Long fineId;

    // Mã đăng ký gói thành viên được thanh toán; có giá trị khi thanh toán gói.
    private Long subscriptionId;

    // Mục đích thanh toán, ví dụ đăng ký gói thành viên hoặc nộp khoản phạt.
    @NotNull(message = "Loại thanh toán là bắt buộc.")
    private PaymentType paymentType;

    // Trạng thái hiện tại của giao dịch.
    private PaymentStatus status;

    // Cổng thanh toán được dùng để xử lý giao dịch.
    @NotNull(message = "Cổng thanh toán là bắt buộc.")
    private PaymentGateway gateway;

    // Số tiền giao dịch theo đơn vị tiền tệ ghi ở trường currency.
    @NotNull(message = "Bắt buộc phải nhập số tiền.")
    @Positive(message = "Số tiền phải là số dương.")
    private Long amount;

    // Mã tiền tệ của số tiền, ví dụ VND.
    private String currency;

    // Mã giao dịch dùng để đối chiếu với cổng thanh toán.
    private String transactionId;

    // Mã thanh toán do cổng thanh toán cấp.
    private String gatewayPaymentId;

    // Mã đơn hàng được gửi hoặc ghi nhận tại cổng thanh toán.
    private String gatewayOrderId;

    // Chữ ký do cổng thanh toán cung cấp để kiểm tra tính xác thực dữ liệu.
    private String gatewaySignature;

    // Nội dung mô tả giao dịch.
    private String description;

    // Lý do giao dịch thất bại, nếu có.
    private String failureReason;

    // Số lần hệ thống đã thử lại giao dịch.
    private Integer retryCount;

    // Thời điểm giao dịch được khởi tạo.
    private LocalDateTime initiatedAt;

    // Thời điểm giao dịch hoàn tất thành công.
    private LocalDateTime completedAt;

    // Thời điểm giao dịch được tạo trong hệ thống.
    private LocalDateTime createdAt;

    // Thời điểm giao dịch được cập nhật gần nhất.
    private LocalDateTime updatedAt;
}
