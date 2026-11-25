package com.library.service.gateway;

import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

import java.net.URI;
import java.util.Objects;

/** Lớp chuyển tiếp lệnh đến SDK PayOS; không lưu dữ liệu hay tự kích hoạt đăng ký thành viên. */
public class PayOSService {
    private final PayOS client;

    // Nhận SDK PayOS đã được cấu hình để thực hiện các yêu cầu đến cổng thanh toán.
    public PayOSService(PayOS client) {
        this.client = Objects.requireNonNull(client);
    }

    /** Tạo liên kết thanh toán; số tiền tính bằng đồng và URL lấy từ cấu hình phía máy chủ. */
    public CreatePaymentLinkResponse createPaymentLink(long orderCode, long amountVnd,
            String description, String returnUrl, String cancelUrl) {
        if (orderCode <= 0 || amountVnd <= 0) {
            throw new IllegalArgumentException("Order code and VND amount must be positive");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Payment description is required");
        }
        validateUrl(returnUrl);
        validateUrl(cancelUrl);
        var request = CreatePaymentLinkRequest.builder()
                .orderCode(orderCode).amount(amountVnd).description(description)
                .returnUrl(returnUrl).cancelUrl(cancelUrl).build();
        // Giữ nguyên lỗi từ SDK để tầng ứng dụng tự xử lý; lỗi hết thời gian chờ không đồng nghĩa đã trả hoặc thất bại.
        return client.paymentRequests().create(request);
    }

    // Lấy trạng thái và thông tin liên kết thanh toán từ PayOS theo mã đơn.
    public vn.payos.model.v2.paymentRequests.PaymentLink getPaymentLink(Long orderCode) {
        if (orderCode == null || orderCode <= 0) throw new IllegalArgumentException("Invalid order code");
        return client.paymentRequests().get(orderCode);
    }

    // Xác minh chữ ký webhook và trả dữ liệu sự kiện hợp lệ từ PayOS.
    public vn.payos.model.webhooks.WebhookData verifyWebhook(java.util.Map<String, Object> body) {
        try {
            return client.webhooks().verify(body);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid payOS webhook signature or payload");
        }
    }

    // Kiểm tra URL trả về hoặc hủy có phải địa chỉ HTTP/HTTPS tuyệt đối hợp lệ hay không.
    public static void validateUrl(String value) {
        try {
            URI uri = URI.create(value);
            if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getUserInfo() != null) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new IllegalArgumentException("Payment return/cancel URL must be an absolute HTTP(S) URL");
        }
    }
}
