package com.library.service.impl;

import com.library.domain.PaymentGateway;
import com.library.domain.PaymentType;
import com.library.domain.NotificationEventType;
import com.library.exception.SubscriptionException;
import com.library.mapper.SubscriptionMapper;
import com.library.model.Subscription;
import com.library.model.SubscriptionPlan;
import com.library.model.User;
import com.library.payload.dto.SubscriptionDTO;
import com.library.payload.request.PaymentInitiateRequest;
import com.library.payload.response.PaymentInitiateResponse;
import com.library.payload.response.PageResponse;
import com.library.repository.SubscriptionPlanRepository;
import com.library.repository.SubscriptionRepository;
import com.library.service.PaymentService;
import com.library.service.NotificationPublisher;
import com.library.service.SubscriptionService;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final UserService userService;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final PaymentService paymentService;
    private final PayOSMembershipPaymentService payOSMembership;
    private final PayOSOrderStore payOSOrderStore;
    private final com.library.repository.PaymentRepository payments;
    private final NotificationPublisher notificationPublisher;

    @Override
    // Tạo yêu cầu đăng ký gói thành viên và khởi tạo thanh toán.
    public PaymentInitiateResponse subscribe(SubscriptionDTO subscriptionDTO) throws Exception {
        payOSMembership.assertAvailable();
        if (subscriptionDTO == null || subscriptionDTO.getPlanId() == null || subscriptionDTO.getId() != null) {
            throw new IllegalArgumentException("A plan ID is required; subscription ID must not be supplied");
        }

        User user = userService.getCurrentUser();

        Long subscriptionId = payOSOrderStore.draftSubscription(subscriptionDTO.getPlanId(),
                user.getId(), subscriptionDTO.getNotes());

        PaymentInitiateRequest paymentInitiateRequest = PaymentInitiateRequest
                .builder()
                .userId(user.getId())
                .subscriptionId(subscriptionId)
                .paymentType(PaymentType.MEMBERSHIP)
                .gateway(PaymentGateway.PAYOS)
                // Số tiền và đơn vị tiền tệ lấy từ đăng ký đã lưu, không lấy từ dữ liệu yêu cầu gửi lên.
                .build();

        return paymentService.initiatePayment(paymentInitiateRequest);
    }

    @Override
    // Lấy gói thành viên hiện còn hiệu lực của người dùng.
    public SubscriptionDTO getUsersActiveSubscription(Long userId) throws Exception {
        User user = userService.getCurrentUser();
        Long targetId = userId == null ? user.getId() : userId;
        if (!java.util.Objects.equals(targetId, user.getId())
                && user.getRole() != com.library.domain.UserRole.ROLE_ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Subscription access denied");
        }

        Subscription subscription = subscriptionRepository
                .findActiveSubscriptionByUserId(targetId, LocalDate.now())
                .orElseThrow(() -> new SubscriptionException("Không tìm thấy gói thành viên đang hoạt động."));

        return subscriptionMapper.toDTO(subscription);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    // Hủy đăng ký thành viên theo quy tắc và lưu lý do hủy.
    public SubscriptionDTO cancelSubscription(Long subscriptionId, String reason) throws SubscriptionException {

        Subscription subscription = subscriptionRepository.findLockedById(subscriptionId)
                .orElseThrow(() -> new SubscriptionException(
                        "Không tìm thấy gói đăng ký với ID này: " + subscriptionId));
        User current;
        try { current = userService.getCurrentUser(); }
        catch (Exception ex) { throw new org.springframework.security.access.AccessDeniedException("Authentication required"); }
        if (current.getRole() != com.library.domain.UserRole.ROLE_ADMIN
                && !java.util.Objects.equals(current.getId(), subscription.getUser().getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Subscription access denied");
        }

        if (!subscription.getIsActive()) {
            throw new SubscriptionException("Gói đăng ký hiện không còn hiệu lực.");
        }

        // Ghi nhận đăng ký đã bị hủy.
        subscription.setIsActive(false);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(reason != null ? reason : "Gói đăng ký đã được hủy.");

        subscription = subscriptionRepository.save(subscription);

        return subscriptionMapper.toDTO(subscription);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    // Kích hoạt đăng ký sau khi xác nhận giao dịch thanh toán thành công.
    public SubscriptionDTO activateSubscription(Long subscriptionId, Long paymentId) throws SubscriptionException {
        throw new SubscriptionException("Legacy activation retired; payOS settlement activates membership atomically");
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    // Lấy danh sách đăng ký thành viên theo trang.
    public List<SubscriptionDTO> getAllSubscriptions(Pageable pageable) {
        return subscriptionMapper.toDTOList(subscriptionRepository.findAll(pageable).getContent());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    // Tìm đăng ký cho màn hình quản trị theo người dùng, gói và trạng thái.
    public PageResponse<SubscriptionDTO> searchAdminSubscriptions(Long userId, Long planId, Boolean active, Pageable pageable) {
        var found = subscriptionRepository.searchAdminSubscriptions(userId, planId, active, pageable);
        return new PageResponse<>(found.getContent().stream().map(subscriptionMapper::toDTO).toList(),
                found.getNumber(), found.getSize(), found.getTotalElements(), found.getTotalPages(),
                found.isLast(), found.isFirst(), found.isEmpty());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    // Tự động tắt các gói đã hết hạn.
    public void deactivateExpiredSubscriptions() throws Exception {
        List<Subscription> expiredSubscriptions = subscriptionRepository
                .findExpiredActiveSubscriptions(LocalDate.now());

        for (Subscription subscription : expiredSubscriptions) {
            subscription.setIsActive(false);
            subscriptionRepository.save(subscription);
            notificationPublisher.publish(
                    subscription.getUser().getId(),
                    null,
                    NotificationEventType.MEMBERSHIP_EXPIRED,
                    "Gói thành viên đã hết hạn",
                    "Gói “" + subscription.getPlanName() + "” đã hết hạn. "
                            + "Bạn có thể đăng ký gói mới để tiếp tục sử dụng quyền lợi mượn sách.",
                    "/user/subscriptions",
                    "SUBSCRIPTION",
                    subscription.getId(),
                    null);
        }
    }

}
