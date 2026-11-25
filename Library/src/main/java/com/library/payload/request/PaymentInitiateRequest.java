package com.library.payload.request;

import com.library.domain.PaymentGateway;
import com.library.domain.PaymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Dữ liệu yêu cầu khởi tạo giao dịch thanh toán cho gói thành viên hoặc khoản phạt. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentInitiateRequest {

    // Mã tài khoản gắn với giao dịch thanh toán.
    @NotNull(message = "ID người dùng là bắt buộc.")
    private Long userId;

    // Mã lượt mượn liên quan đến khoản phạt; không dùng khi thanh toán gói thành viên.
    private Long bookLoanId;

    // Mục đích thanh toán, ví dụ gói thành viên hoặc khoản phạt.
    @NotNull(message = "Thanh toán là bắt buộc.")
    private PaymentType paymentType;

    // Cổng dùng để thanh toán; hiện hệ thống chỉ hỗ trợ PAYOS.
    @NotNull(message = "Cổng thanh toán là bắt buộc.")
    private PaymentGateway gateway;

    // Số tiền cần thanh toán.
    @NotNull(message = "Bắt buộc phải nhập số tiền.")
    @Positive(message = "Số tiền phải là số dương.")
    private Long amount;

    // Nội dung mô tả giao dịch hiển thị cho người dùng hoặc cổng thanh toán.
    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự.")
    private String description;

    // Mã khoản phạt cần thanh toán; chỉ dùng cho loại thanh toán tiền phạt.
    private Long fineId;

    // Mã đăng ký gói thành viên cần thanh toán; chỉ dùng cho loại thanh toán gói.
    private Long subscriptionId;

    // Địa chỉ quay lại website sau khi giao dịch thành công.
    @Size(max = 500, message = "URL khi thành công không được vượt quá 500 ký tự.")
    private String successUrl;

    // Địa chỉ quay lại website nếu người dùng hủy giao dịch.
    @Size(max = 500, message = "URL hủy không được vượt quá 500 ký tự.")
    private String cancelUrl;
}
