package com.library.controller;

import com.library.exception.SubscriptionException;
import com.library.exception.ActiveMembershipException;
import com.library.payload.dto.SubscriptionDTO;
import com.library.payload.response.ApiResponse;
import com.library.payload.response.PaymentInitiateResponse;
import com.library.payload.response.PageResponse;
import com.library.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    // Trả HTTP 409 nếu người dùng đã có gói thành viên đang hoạt động.
    @ExceptionHandler(ActiveMembershipException.class)
    public ResponseEntity<?> activeMembership() {
        return ResponseEntity.status(409).body(new ApiResponse(
                "Đã có một tư cách thành viên đang hoạt động", false));
    }

    // Trả HTTP 409 khi không thể thực hiện thay đổi gói thành viên.
    @ExceptionHandler(SubscriptionException.class)
    public ResponseEntity<?> subscriptionConflict() {
        return ResponseEntity.status(409).body(new ApiResponse("Không thể thay đổi gói đăng ký", false));
    }

    // Trả HTTP 503 nếu dịch vụ tạo thanh toán gói đang tạm thời không khả dụng.
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> paymentUnavailable() {

        return ResponseEntity.status(503).body(new ApiResponse(
                "Tính năng thanh toán gói đăng ký tạm thời không khả dụng", false));
    }

    // Trả HTTP 400 nếu yêu cầu đăng ký gói có dữ liệu không hợp lệ.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> invalidRequest() {

        return ResponseEntity.badRequest().body(new ApiResponse("Yêu cầu đăng ký không hợp lệ", false));
    }

    // Trả HTTP 403 nếu tài khoản không được phép thực hiện nghiệp vụ gói thành viên.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> denied() {

        return ResponseEntity.status(403).body(new ApiResponse("Quyền truy cập đăng ký bị từ chối", false));
    }

    // Tạo đơn đăng ký thành viên và khởi tạo thông tin/link thanh toán.
    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribe(
            @RequestBody SubscriptionDTO subscription
    ) throws Exception {
        PaymentInitiateResponse dto = subscriptionService.subscribe(subscription);

        return ResponseEntity.ok(dto);
    }

    // Lấy gói đang có hiệu lực của tài khoản hiện tại hoặc tài khoản được quản trị viên tra cứu.
    @GetMapping("/user/active")
    public ResponseEntity<?> getUsersActiveSubscription(
            @RequestParam(required = false) Long userId
    ) throws Exception {

        try {
            SubscriptionDTO dto = subscriptionService.getUsersActiveSubscription(userId);
            return ResponseEntity.ok(dto);
        } catch (SubscriptionException notFound) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Không tìm thấy gói thành viên đang hoạt động.");
        }
    }

    // Quản trị viên lấy danh sách gói đã đăng ký theo trang.
    @GetMapping("/admin")
    public ResponseEntity<?> getAllSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        validatePage(page, size);
        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        List<SubscriptionDTO> dtoList = subscriptionService.getAllSubscriptions(pageable);

        return ResponseEntity.ok(dtoList);
    }

    // Quản trị viên lọc các gói đăng ký theo người dùng, loại gói và trạng thái hiệu lực.
    @GetMapping("/admin/search")
    public ResponseEntity<PageResponse<SubscriptionDTO>> searchAdminSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long planId,
            @RequestParam(required = false) Boolean active) {
        if ((userId != null && userId < 1)
                || (planId != null && planId < 1)) {
            throw new IllegalArgumentException("Invalid subscription search");
        }
        validatePage(page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));

        return ResponseEntity.ok(subscriptionService.searchAdminSubscriptions(userId, planId, active, pageable));
    }

    // Quản trị viên chạy thao tác ngừng hiệu lực các gói đã hết hạn.
    @PostMapping("/admin/deactivate-expired")
    public ResponseEntity<?> deactivateExpiredSubscriptions() throws Exception {
        subscriptionService.deactivateExpiredSubscriptions();
        ApiResponse res = new ApiResponse("Đã ngừng các gói đăng ký hết hạn.", true);

        return ResponseEntity.ok(res);
    }

    // Kiểm tra số trang và số dòng mỗi trang trước khi truy vấn danh sách.
    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid subscription page");
        }
    }

    // Hủy gói thành viên của người dùng theo mã gói đăng ký.
    @PostMapping("/cancel/{subscriptionId}")
    public ResponseEntity<?> cancelSubscription(
            @PathVariable Long subscriptionId,
            @RequestParam(required = false) String reason) throws SubscriptionException {

        SubscriptionDTO subscription = subscriptionService
                .cancelSubscription(subscriptionId, reason);

        return ResponseEntity.ok(subscription);
    }

    // Chức năng kích hoạt thủ công cũ; hệ thống tự kích hoạt qua PayOS sau khi xác nhận thanh toán.
    @PostMapping("/activate")
    public ResponseEntity<?> activateSubscription(
            @RequestParam Long subscriptionId,
            @RequestParam Long paymentId) throws SubscriptionException {
        SubscriptionDTO subscription = subscriptionService
                .activateSubscription(subscriptionId, paymentId);

        return ResponseEntity.ok(subscription);
    }
}
