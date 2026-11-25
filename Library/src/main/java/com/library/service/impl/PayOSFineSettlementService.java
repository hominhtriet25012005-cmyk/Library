package com.library.service.impl;

import com.library.domain.*;
import com.library.repository.*;
import com.library.service.NotificationPublisher;
import jakarta.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.Objects;

/** Chỉ được gọi sau khi đã thực hiện chữ ký và xác minh qua cổng phía máy chủ (server-side gateway). */
@Service
@RequiredArgsConstructor
public class PayOSFineSettlementService {
    private final PaymentRepository payments;
    private final FineRepository fines;
    private final NotificationPublisher notificationPublisher;
    @PersistenceContext private EntityManager entityManager;

    @Transactional
    // Ghi nhận thanh toán khoản phạt sau khi đã xác minh kết quả PayOS.
    public void complete(Long id, String linkId, Long amount, String currency, String reference) {
        var observed = payments.findById(id).orElseThrow();
        if (observed.getFine() == null) throw new IllegalArgumentException("Fine payment required");
        // Việc tạo và từ bỏ đều tuân theo cùng một thứ tự khóa:
        // ưu tiên các phần tử nhỏ hơn (fine-first lock order).
        var fine = fines.findLockedById(observed.getFine().getId()).orElseThrow();
        var payment = payments.findLockedById(id).orElseThrow();
        entityManager.refresh(fine, LockModeType.PESSIMISTIC_WRITE);
        entityManager.refresh(payment, LockModeType.PESSIMISTIC_WRITE);

        if (payment.getGateway() != PaymentGateway.PAYOS || payment.getPaymentType() != PaymentType.FINE
                || payment.getFine() == null || !Objects.equals(payment.getFine().getId(), fine.getId())
                || payment.getSubscription() != null || payment.getBookLoan() == null
                || !Objects.equals(payment.getBookLoan().getId(), fine.getBookLoan().getId())
                || !Objects.equals(payment.getUser().getId(), fine.getUser().getId())
                || !"VND".equals(currency) || !"VND".equals(payment.getCurrency())
                || amount == null || amount <= 0 || !amount.equals(payment.getAmount())
                || linkId == null || linkId.isBlank() || linkId.length() > 255
                || reference == null || reference.isBlank() || reference.length() > 100
                || (payment.getGatewayOrderId() != null && !linkId.equals(payment.getGatewayOrderId()))) {
            throw new IllegalArgumentException("Payment evidence does not match stored fine order");
        }
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            if (!reference.equals(payment.getGatewayPaymentId()))
                throw new IllegalArgumentException("Receipt mismatch");
            publishSuccessfulFinePayment(payment, fine);
            return;
        }
        if ((payment.getStatus() != PaymentStatus.PENDING && payment.getStatus() != PaymentStatus.PROCESSING)
                || fine.getAmount() == null || fine.getAmountPaid() == null || fine.getAmountPaid() < 0
                || fine.getAmountPaid() > fine.getAmount() || amount != fine.getAmount() - fine.getAmountPaid()) {
            throw new IllegalStateException("Fine payment requires manual reconciliation");
        }
        fine.applyPayment(amount);
        fine.setTransactionId(reference);
        payment.setGatewayOrderId(linkId);
        payment.setGatewayPaymentId(reference);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setCompletedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
        fines.saveAndFlush(fine);
        payments.saveAndFlush(payment);
        publishSuccessfulFinePayment(payment, fine);
    }

    // Thông báo kết quả thanh toán tiền phạt thành công cho người dùng.
    private void publishSuccessfulFinePayment(com.library.model.Payment payment, com.library.model.Fine fine) {
        NotificationEventType fineEvent = fine.getStatus() == FineStatus.PAID
                ? NotificationEventType.FINE_PAID
                : NotificationEventType.FINE_PARTIALLY_PAID;
        String fineTitle = fine.getStatus() == FineStatus.PAID
                ? "Khoản phạt đã được thanh toán"
                : "Khoản phạt đã được thanh toán một phần";
        notificationPublisher.publish(
                payment.getUser().getId(),
                null,
                fineEvent,
                fineTitle,
                "Hệ thống đã ghi nhận thanh toán " + payment.getAmount()
                        + " đ cho khoản phạt #" + fine.getId() + ".",
                "/user/my-fines",
                "FINE",
                fine.getId(),
                fine.getAmountPaid() == null ? null : "PAID:" + fine.getAmountPaid());
        notificationPublisher.publish(
                payment.getUser().getId(),
                null,
                NotificationEventType.PAYMENT_SUCCEEDED,
                "Thanh toán payOS thành công",
                "Giao dịch " + payment.getAmount() + " đ cho khoản phạt #"
                        + fine.getId() + " đã thành công.",
                "/user/my-fines",
                "PAYMENT",
                payment.getId(),
                null);
    }
}
