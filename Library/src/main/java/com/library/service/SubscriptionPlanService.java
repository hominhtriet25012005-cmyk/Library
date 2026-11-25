package com.library.service;

import com.library.model.SubscriptionPlan;
import com.library.payload.dto.SubscriptionPlanDTO;

import java.util.List;

public interface SubscriptionPlanService {

    // Tạo gói thành viên mới.
    SubscriptionPlanDTO createSubscriptionPlan(SubscriptionPlanDTO planDTO);


    // Cập nhật thông tin gói thành viên theo mã.
    SubscriptionPlanDTO updateSubscriptionPlan(Long planId, SubscriptionPlanDTO planDTO);

    /**
     * Xóa hẳn gói chưa từng được dùng trong lịch sử đăng ký.
     * Nếu đã có lịch sử đăng ký, thao tác bị từ chối và dữ liệu được giữ nguyên.
     *
     * @return true nếu bản ghi gói đã được xóa
     */
    boolean deleteSubscriptionPlan(Long planId);

    // Lấy toàn bộ gói thành viên cho màn hình quản trị.
    List<SubscriptionPlanDTO> getAllSubscriptionPlan();

    // Lấy các gói thành viên đang được mở đăng ký.
    List<SubscriptionPlanDTO> getAvailableSubscriptionPlans();

    // Tìm gói thành viên theo mã gói.
    SubscriptionPlan getBySubscriptionPlanCode(String subscriptionPlanCode);

}
