package com.library.controller;

import com.library.domain.FineStatus;
import com.library.domain.FineType;
import com.library.payload.dto.FineDTO;
import com.library.payload.request.WaiveFineRequest;
import com.library.payload.response.PageResponse;
import com.library.payload.response.PaymentInitiateResponse;
import com.library.payload.response.ApiResponse;
import com.library.service.FineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/fines")
public class FineController {

    private final FineService fineService;

    // Chuyển lỗi thiếu quyền thành phản hồi HTTP 403 dễ hiểu.
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    ResponseEntity<?> denied() {

        return ResponseEntity.status(403).body(new ApiResponse("Quyền truy cập bị từ chối", false));
    }

    // Chuyển dữ liệu yêu cầu thanh toán không hợp lệ thành phản hồi HTTP 400.
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<?> invalid() {

        return ResponseEntity.badRequest().body(new ApiResponse("Yêu cầu thanh toán tiền phạt không hợp lệ", false));
    }

    // Báo HTTP 409 khi trạng thái tiền phạt chưa cho phép thanh toán.
    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<?> unavailable() {

        return ResponseEntity.status(409).body(new ApiResponse(
                "Không thể thanh toán tiền phạt; có thể cần thực hiện đối soát", false));
    }

    // Tạo hoặc tiếp tục giao dịch thanh toán cho khoản phạt của người dùng.
    @PostMapping("/{id}/pay")
    public ResponseEntity<?> payFine(
            @PathVariable Long id,
            @RequestParam(required = false) String transactionId
    ) throws Exception {
        PaymentInitiateResponse res = fineService.payFine(id, transactionId);

        return ResponseEntity.ok(res);
    }

    // Quản trị viên miễn hoặc điều chỉnh khoản phạt theo lý do được gửi lên.
    @PostMapping("/waive")
    public ResponseEntity<?> waiveFine(
            @Valid @RequestBody WaiveFineRequest waiveFineRequest
    ) throws Exception {
        FineDTO fineDTO = fineService.waiveFine(waiveFineRequest);

        return ResponseEntity.ok(fineDTO);
    }

    // Lấy các khoản phạt của tài khoản đang đăng nhập, có thể lọc theo trạng thái và loại.
    @GetMapping("/my")
    public ResponseEntity<?> getMyFines(
            @RequestParam(required = false) FineStatus status,
            @RequestParam(required = false) FineType type
    ) throws Exception {
        List<FineDTO> fines = fineService.getMyFines(status, type);

        return ResponseEntity.ok(fines);
    }

    // Quản trị viên xem và lọc danh sách khoản phạt theo người dùng, trạng thái và loại.
    @GetMapping
    public ResponseEntity<?> getAllFines(
            @RequestParam(required = false) FineStatus status,
            @RequestParam(required = false) FineType type,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        if (page < 0 || size < 1 || size > 100 || (userId != null && userId < 1)) {
            throw new IllegalArgumentException("Thông số phân trang hoặc ID người dùng không hợp lệ");
        }

        PageResponse<FineDTO> fines = fineService
                .getAllFines(status, type, userId, page, size);

        return ResponseEntity.ok(fines);
    }
}
