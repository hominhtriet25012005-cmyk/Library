package com.library.service;


import com.library.payload.dto.PaymentDTO;
import com.library.payload.request.PaymentInitiateRequest;
import com.library.payload.response.PaymentInitiateResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentService {

    // Khởi tạo giao dịch theo loại thanh toán được yêu cầu.
    PaymentInitiateResponse initiatePayment(PaymentInitiateRequest request) throws Exception;

    // Lấy toàn bộ giao dịch theo trang cho màn hình quản trị.
    Page<PaymentDTO> getAllPayments(Pageable pageable);

    // Tìm giao dịch theo từ khóa, loại và trạng thái, có phân trang.
    Page<PaymentDTO> searchPayments(Pageable pageable, String search, com.library.domain.PaymentType type, com.library.domain.PaymentStatus status);
}
