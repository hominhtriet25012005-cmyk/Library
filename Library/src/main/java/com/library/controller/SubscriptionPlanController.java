package com.library.controller;

import com.library.payload.dto.SubscriptionPlanDTO;
import com.library.payload.response.ApiResponse;
import com.library.service.SubscriptionPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subscription-plans")
public class SubscriptionPlanController {

    private final SubscriptionPlanService subscriptionPlanService;

    // Lấy các gói thành viên đang được mở bán để người dùng lựa chọn.
    @GetMapping
    public ResponseEntity<?> getAllSubscriptionPlans() {
        List<SubscriptionPlanDTO> plans = subscriptionPlanService.getAvailableSubscriptionPlans();

        return ResponseEntity.ok(plans);
    }

    // Quản trị viên xem toàn bộ gói, kể cả gói hiện không mở bán.
    @GetMapping("/admin")
    public ResponseEntity<?> getAdminSubscriptionPlans() {
        List<SubscriptionPlanDTO> plans = subscriptionPlanService.getAllSubscriptionPlan();

        return ResponseEntity.ok(plans);
    }

    // Quản trị viên tạo một gói thành viên mới.
    @PostMapping("/admin/create")
    public ResponseEntity<?> createSubscriptionPlan(
            @Valid @RequestBody SubscriptionPlanDTO subscriptionPlanDTO
    ) {
        SubscriptionPlanDTO plans = subscriptionPlanService.createSubscriptionPlan(
                subscriptionPlanDTO
        );

        return ResponseEntity.ok(plans);
    }

    // Quản trị viên cập nhật thông tin gói thành viên theo mã.
    @PutMapping("/admin/{id}")
    public ResponseEntity<?> updateSubscriptionPlan(
             @Valid @RequestBody SubscriptionPlanDTO subscriptionPlanDTO,
            @PathVariable Long id
    ) {
        SubscriptionPlanDTO plans = subscriptionPlanService.updateSubscriptionPlan(
                id, subscriptionPlanDTO
        );

        return ResponseEntity.ok(plans);
    }

    // Quản trị viên ngừng hoặc xóa gói thành viên theo mã.
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> deleteSubscriptionPlan(
            @PathVariable Long id
    ) {
        subscriptionPlanService.deleteSubscriptionPlan(id);
        ApiResponse res = new ApiResponse("Đã xóa gói thành công.", true);

        return ResponseEntity.ok(res);
    }
}
