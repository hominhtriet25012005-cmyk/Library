package com.library.controller;

import com.library.service.impl.PayOSConfirmationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import com.library.payload.response.ApiResponse;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PayOSController {

    private final PayOSConfirmationService confirmation;

    // Lấy các đơn gói thành viên đang chờ thanh toán của tài khoản hiện tại.
    @GetMapping("/membership/pending")
    public java.util.List<PayOSConfirmationService.Status> pendingMemberships() {
        return confirmation.pendingMemberships();
    }

    // Kiểm tra lại đơn với PayOS và trả liên kết để người dùng tiếp tục thanh toán nếu còn hiệu lực.
    @PostMapping("/{id}/resume")
    public PayOSConfirmationService.Resume resume(@PathVariable Long id) {
        return confirmation.resume(id);
    }

    // Nhận thông báo từ PayOS, kiểm tra chữ ký và cập nhật kết quả giao dịch.
    @PostMapping("/webhook/payos")
    public Map<String, String> webhook(@RequestBody Map<String, Object> body) {

        return Map.of("Kết quả", confirmation.webhook(body));
    }

    // Lấy trạng thái giao dịch đã ghi nhận trong hệ thống.
    @GetMapping("/{id}/status")
    public PayOSConfirmationService.Status status(@PathVariable Long id) {

        return confirmation.status(id); }

    // Đối chiếu lại trạng thái đơn với PayOS khi cần xác nhận giao dịch.
    @PostMapping("/{id}/reconcile")
    public PayOSConfirmationService.Status reconcile(@PathVariable Long id) {

        return confirmation.reconcile(id); }

    // Trả HTTP 403 khi tài khoản không được phép xem hoặc xử lý đơn thanh toán.
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<?> denied() {

        return ResponseEntity.status(403).body(new ApiResponse("Truy cập bị từ chối", false)); }

    // Trả HTTP 400 khi dữ liệu hoặc bằng chứng thanh toán không hợp lệ.
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<?> invalid() {

        return ResponseEntity.badRequest().body(new ApiResponse("Bằng chứng thanh toán không hợp lệ", false)); }

    // Giữ nguyên mã HTTP của lỗi không tìm thấy đơn hoặc dịch vụ thanh toán tạm ngừng.
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> statusError(ResponseStatusException ex) {

        return ResponseEntity.status(ex.getStatusCode()).body(
                new ApiResponse("Yêu cầu thanh toán không khả dụng", false));
    }

    // Trả HTTP 503 khi xử lý thanh toán gặp lỗi tạm thời để PayOS có thể gửi lại.
    @ExceptionHandler(RuntimeException.class)
    ResponseEntity<?> temporaryFailure() {

        // Chưa cập nhật được giao dịch thì không trả mã thành công, để PayOS có thể gửi lại thông báo.
        return ResponseEntity.status(503).body(new ApiResponse(
                "Giao dịch thanh toán cần được thực hiện lại hoặc đối soát", false));
    }
}
