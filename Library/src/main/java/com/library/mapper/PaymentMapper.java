package com.library.mapper;

import com.library.model.Payment;
import com.library.payload.dto.PaymentDTO;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    // Chuyển giao dịch thanh toán thành dữ liệu phản hồi, chỉ gồm thông tin an toàn cần thiết.
    public PaymentDTO toDTO(Payment payment) {

        if (payment == null) {
            return null;
        }
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());

        // Thông tin người thanh toán.
        if (payment.getUser() != null) {
            dto.setUserId(payment.getUser().getId());
            dto.setUserName(payment.getUser().getFullName());
            dto.setUserEmail(payment.getUser().getEmail());
        }

        if (payment.getBookLoan() != null) dto.setBookLoanId(payment.getBookLoan().getId());
        if (payment.getFine() != null) dto.setFineId(payment.getFine().getId());

        // Mã gói thành viên liên quan, nếu giao dịch dùng để đăng ký gói.
        if (payment.getSubscription() != null) {
            dto.setSubscriptionId(payment.getSubscription().getId());
        }

        dto.setPaymentType(payment.getPaymentType());
        dto.setStatus(payment.getStatus());
        dto.setGateway(payment.getGateway());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setTransactionId(payment.getTransactionId());
        dto.setGatewayPaymentId(payment.getGatewayPaymentId());
        dto.setGatewayOrderId(payment.getGatewayOrderId());

        // Không đưa chữ ký xác thực của cổng thanh toán vào dữ liệu trả về.
        dto.setDescription(payment.getDescription());
        dto.setFailureReason(payment.getFailureReason());
        dto.setInitiatedAt(payment.getInitiatedAt());
        dto.setCompletedAt(payment.getCompletedAt());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());

        return dto;
    }
}
