package com.library.service;

import com.library.exception.SubscriptionException;
import com.library.payload.dto.SubscriptionDTO;
import com.library.payload.response.PaymentInitiateResponse;
import com.library.payload.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SubscriptionService {

    // Tạo yêu cầu đăng ký gói thành viên và khởi tạo thanh toán.
    PaymentInitiateResponse subscribe(SubscriptionDTO subscriptionDTO) throws Exception;

    // Lấy gói thành viên hiện còn hiệu lực của người dùng.
    SubscriptionDTO getUsersActiveSubscription(Long userId) throws Exception;

    // Hủy đăng ký thành viên và lưu lý do hủy.
    SubscriptionDTO cancelSubscription(Long subscriptionId, String reason) throws SubscriptionException;

    // Kích hoạt đăng ký sau khi giao dịch thanh toán được xác nhận thành công.
    SubscriptionDTO activateSubscription(Long subscriptionId, Long paymentId) throws SubscriptionException;

    // Lấy danh sách đăng ký thành viên theo trang.
    List<SubscriptionDTO> getAllSubscriptions(Pageable pageable);

    // Tìm đăng ký cho màn hình quản trị theo người dùng, gói và trạng thái.
    PageResponse<SubscriptionDTO> searchAdminSubscriptions(Long userId, Long planId, Boolean active, Pageable pageable);

    // Tắt các đăng ký đã hết hạn.
    void deactivateExpiredSubscriptions() throws Exception;
}
