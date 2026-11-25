package com.library.service.impl;

import com.library.payload.response.PaymentInitiateResponse;
import com.library.service.UserService;
import com.library.service.gateway.PayOSService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Objects;

@Service
public class PayOSMembershipPaymentService {
    private final PayOSOrderStore store;
    private final PayOSPaymentStateStore paymentStates;
    private final PayOSConfirmationService confirmation;
    private final UserService users;
    private final ObjectProvider<PayOSService> gateways;
    private final boolean creationEnabled;
    private final String returnUrl;
    private final String cancelUrl;

    public PayOSMembershipPaymentService(PayOSOrderStore store, PayOSPaymentStateStore paymentStates,
            PayOSConfirmationService confirmation, UserService users,
            ObjectProvider<PayOSService> gateways,
            @Value("${payos.creation-enabled:false}") boolean creationEnabled,
            @Value("${payos.return-url:}") String returnUrl,
            @Value("${payos.cancel-url:}") String cancelUrl) {
        this.store = store;
        this.paymentStates = paymentStates;
        this.confirmation = confirmation;
        this.users = users;
        this.gateways = gateways;
        this.creationEnabled = creationEnabled;
        this.returnUrl = returnUrl;
        this.cancelUrl = cancelUrl;
    }

    // Kiểm tra PayOS đã được cấu hình đủ để nhận thanh toán hay chưa.
    public void assertAvailable() {
        if (!creationEnabled || gateways.getIfAvailable() == null) {
            throw new IllegalStateException("payOS payment creation is disabled");
        }
        PayOSService.validateUrl(returnUrl);
        PayOSService.validateUrl(cancelUrl);
    }

    // Chuẩn bị và khởi tạo đơn thanh toán PayOS cho đăng ký thành viên.
    public PaymentInitiateResponse initiate(Long subscriptionId) throws Exception {
        assertAvailable();

        if (subscriptionId == null) throw new IllegalArgumentException("Subscription ID is required");
        var prepared = store.prepare(subscriptionId, users.getCurrentUser().getId());

        return initiatePrepared(prepared);
    }

    // Tạo liên kết thanh toán cho đơn đã chuẩn bị và lưu thông tin liên kết.
    public PaymentInitiateResponse initiatePrepared(PayOSOrderStore.Prepared prepared) {
        assertAvailable();
        var payment = prepared.payment();
        var response = PaymentInitiateResponse.builder().paymentId(payment.getId())
                .orderCode(payment.getId()).transactionId(payment.getTransactionId())
                .gateway(payment.getGateway()).amount(payment.getAmount()).currency(payment.getCurrency())
                .description(payment.getDescription()).status(payment.getStatus());
        if (!prepared.newlyCreated()) {
            // Không bao giờ tạo lại một đơn hàng không chắc chắn. C1 sẽ thực hiện đối soát/quyết toán cho chính đơn hàng đó.
            vn.payos.model.v2.paymentRequests.PaymentLink link;
            try {
                link = gateways.getObject().getPaymentLink(payment.getId());
            } catch (RuntimeException ex) {
                throw new IllegalStateException("Payment " + payment.getId()
                        + " could not be reconciled; do not create a replacement order");
            }

            if (!Objects.equals(link.getOrderCode(), payment.getId())
                    || !Objects.equals(link.getAmount(), payment.getAmount())
                    || link.getId() == null || link.getId().isBlank()
                    || (payment.getGatewayOrderId() != null && !payment.getGatewayOrderId().equals(link.getId()))) {
                throw new IllegalStateException("payOS order mismatch; reconciliation required");
            }

            if (link.getStatus() == vn.payos.model.v2.paymentRequests.PaymentLinkStatus.PAID) {
                var settled = confirmation.reconcile(payment.getId());
                return response.paymentLinkId(link.getId()).status(settled.status()).success(true)
                        .message("Thanh toán đã được xác nhận và cập nhật thành công.")
                        .build();
            }

            payment = paymentStates.synchronizeNonPaidStatus(payment.getId(), link.getStatus());
            if (payment.getStatus() == com.library.domain.PaymentStatus.CANCELLED
                    || payment.getStatus() == com.library.domain.PaymentStatus.FAILED) {
                return response.paymentLinkId(link.getId()).status(payment.getStatus()).success(false)
                        .message("Đơn payOS cũ đã kết thúc. Vui lòng quay lại và tạo một đơn thanh toán mới.")
                        .build();
            }

            return response.paymentLinkId(link.getId()).success(false)
                    .status(payment.getStatus())
                    .message(link.getStatus() == vn.payos.model.v2.paymentRequests.PaymentLinkStatus.UNDERPAID
                            ? "Đơn thanh toán chưa đủ tiền và cần được đối soát thủ công; không tạo đơn khác."
                            : "Đơn thanh toán hiện tại vẫn đang chờ xác nhận; không tạo đơn khác.")
                    .build();
        }
        try {
            var link = gateways.getObject().createPaymentLink(payment.getId(), payment.getAmount(),
                    payment.getDescription(), returnUrl, cancelUrl);

            if (!Objects.equals(link.getOrderCode(), payment.getId())
                    || !Objects.equals(link.getAmount(), payment.getAmount())
                    || !"VND".equals(link.getCurrency()) || link.getPaymentLinkId() == null
                    || link.getPaymentLinkId().isBlank() || link.getQrCode() == null || link.getQrCode().isBlank()) {
                throw new IllegalStateException("payOS returned mismatched order data");
            }
            PayOSService.validateUrl(link.getCheckoutUrl());
            payment = store.attachLink(payment.getId(), link.getPaymentLinkId());

            return response.paymentLinkId(link.getPaymentLinkId()).qrCode(link.getQrCode())
                    .checkoutUrl(link.getCheckoutUrl()).status(payment.getStatus()).success(true)
                    .message("Payment link created; payment has not been confirmed").build();
        } catch (RuntimeException ex) {
            // Duy trì thứ tự các giao dịch đã cam kết để phục vụ công tác đối soát;
            // không tiết lộ các bí mật hoặc lỗi của nhà cung cấp.
            throw new IllegalStateException("Payment " + payment.getId()
                    + " requires reconciliation; do not create a replacement order");
        }
    }
}
