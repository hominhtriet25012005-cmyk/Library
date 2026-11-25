package com.library.service.impl;

import com.library.mapper.SubscriptionPlanMapper;
import com.library.exception.BusinessConflictException;
import com.library.exception.ResourceNotFoundException;
import com.library.model.SubscriptionPlan;
import com.library.model.User;
import com.library.payload.dto.SubscriptionPlanDTO;
import com.library.repository.SubscriptionPlanRepository;
import com.library.service.SubscriptionPlanService;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionPlanServiceImpl implements SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionPlanMapper planMapper;
    private final UserService userService;
    private final SubscriptionPlanRepository subscriptionPlanRepository;

    @Override
    // Kiểm tra dữ liệu và tạo gói thành viên mới.
    public SubscriptionPlanDTO createSubscriptionPlan(SubscriptionPlanDTO planDTO) {

        if (planDTO.getId() != null) {
            throw new com.library.exception.InvalidSubscriptionPlanCreationException();
        }

        if (planRepository.existsByPlanCode(planDTO.getPlanCode())) {
            throw new BusinessConflictException(
                    "SUBSCRIPTION_PLAN_CODE_EXISTS",
                    "Mã gói đã tồn tại."
            );
        }
        SubscriptionPlan plan = planMapper.toEntity(planDTO);
        // Phiên bản hiện tại chưa có thao tác ngừng bán; gói mới được bật trạng thái hoạt động.
        plan.setIsActive(true);

        User currentUser = userService.getCurrentUser();
        plan.setCreatedBy(currentUser.getFullName());
        plan.setUpdatedBy(currentUser.getFullName());
        SubscriptionPlan savedPlan = planRepository.save(plan);

        return planMapper.toDTO(savedPlan);
    }

    @Override
    // Cập nhật gói thành viên sau khi kiểm tra giá và các giới hạn.
    public SubscriptionPlanDTO updateSubscriptionPlan(Long planId, SubscriptionPlanDTO planDTO) {
        SubscriptionPlan existingPlan = planRepository.findById(planId).orElseThrow(
                () -> new ResourceNotFoundException("SUBSCRIPTION_PLAN_NOT_FOUND", "Không tìm thấy gói dịch vụ!")
        );

        planMapper.updateEntity(existingPlan, planDTO);
        User currentUser = userService.getCurrentUser();
        existingPlan.setUpdatedBy(currentUser.getFullName());
        SubscriptionPlan updatedPlan = planRepository.save(existingPlan);
        return planMapper.toDTO(updatedPlan);
    }

    @Override
    @Transactional
    // Xóa gói nếu chưa có đăng ký sử dụng; nếu không thì từ chối xóa.
    public boolean deleteSubscriptionPlan(Long planId) {
        SubscriptionPlan existingPlan = planRepository.findById(planId).orElseThrow(
                () -> new ResourceNotFoundException("SUBSCRIPTION_PLAN_NOT_FOUND", "Không tìm thấy gói dịch vụ!")
        );

        if (!planRepository.hasSubscriptionHistory(planId)) {
            planRepository.delete(existingPlan);
            return true;
        }

        throw new BusinessConflictException(
                "SUBSCRIPTION_PLAN_HAS_HISTORY",
                "Không thể xóa gói vì đã có lịch sử đăng ký. Lịch sử và trạng thái gói được giữ nguyên."
        );
    }

    @Override
    // Lấy toàn bộ gói thành viên cho quản trị viên.
    public List<SubscriptionPlanDTO> getAllSubscriptionPlan() {
        List<SubscriptionPlan> planList = planRepository.findAllPlans();

        return planList.stream().map(
                planMapper::toDTO
        ).collect(Collectors.toList());
    }

    @Override
    // Lấy các gói thành viên đang mở đăng ký.
    public List<SubscriptionPlanDTO> getAvailableSubscriptionPlans() {
        return planRepository.findSellingPlans().stream().map(planMapper::toDTO).map(plan -> {
            plan.setAdminNotes(null);
            plan.setCreatedBy(null);
            plan.setUpdatedBy(null);
            return plan;
        }).toList();
    }


    @Override
    // Tìm gói thành viên theo mã gói.
    public SubscriptionPlan getBySubscriptionPlanCode(String subscriptionPlanCode) {
        SubscriptionPlan plan = subscriptionPlanRepository.findByPlanCode(subscriptionPlanCode);
        if (plan == null) {
            throw new ResourceNotFoundException("SUBSCRIPTION_PLAN_NOT_FOUND", "Không tìm thấy gói dịch vụ!");
        }
        return plan;
    }
}
