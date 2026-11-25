package com.library.mapper;

import com.library.model.SubscriptionPlan;
import com.library.payload.dto.SubscriptionPlanDTO;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class SubscriptionPlanMapper {

    // Chuyển gói thành viên trong cơ sở dữ liệu thành dữ liệu trả về cho giao diện.
    public SubscriptionPlanDTO toDTO(SubscriptionPlan plan) {
        if (plan == null) {
            return null;
        }

        SubscriptionPlanDTO dto = new SubscriptionPlanDTO();
        dto.setId(plan.getId());
        dto.setPlanCode(plan.getPlanCode());
        dto.setName(plan.getName());
        dto.setDescription(plan.getDescription());
        dto.setDurationDays(plan.getDurationDays());
        dto.setPrice(plan.getPrice());
        dto.setCurrency(plan.getCurrency());
        dto.setMaxBooksAllowed(plan.getMaxBooksAllowed());
        dto.setMaxDaysPerBook(plan.getMaxDaysPerBook());
        dto.setDisplayOrder(plan.getDisplayOrder());
        dto.setIsActive(plan.getIsActive());
        dto.setIsFeatured(plan.getIsFeatured());
        dto.setBadgeText(plan.getBadgeText());
        dto.setAdminNotes(plan.getAdminNotes());
        dto.setCreatedAt(plan.getCreatedAt());
        dto.setUpdatedAt(plan.getUpdatedAt());
        dto.setCreatedBy(plan.getCreatedBy());
        dto.setUpdatedBy(plan.getUpdatedBy());

        return dto;
    }

    // Tạo gói thành viên mới từ dữ liệu nhận được và kiểm tra giá, loại tiền.
    public SubscriptionPlan toEntity(SubscriptionPlanDTO dto) {
        if (dto == null) {
            return null;
        }

        SubscriptionPlan plan = new SubscriptionPlan();
        // Mã định danh do cơ sở dữ liệu tạo; không lấy mã do phía giao diện gửi lên.
        plan.setPlanCode(dto.getPlanCode());
        plan.setName(dto.getName());
        plan.setDescription(dto.getDescription());
        plan.setDurationDays(dto.getDurationDays());
        plan.setPrice(validatePrice(dto.getPrice()));
        plan.setCurrency(normalizeCurrency(dto.getCurrency()));
        plan.setMaxBooksAllowed(dto.getMaxBooksAllowed());
        plan.setMaxDaysPerBook(dto.getMaxDaysPerBook());
        plan.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);
        plan.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        plan.setIsFeatured(dto.getIsFeatured() != null ? dto.getIsFeatured() : false);
        plan.setBadgeText(dto.getBadgeText());
        plan.setAdminNotes(dto.getAdminNotes());
        plan.setCreatedBy(dto.getCreatedBy());
        plan.setUpdatedBy(dto.getUpdatedBy());

        return plan;
    }

    /** Cập nhật thông tin được phép sửa của gói thành viên từ dữ liệu giao diện. */
    public void updateEntity(SubscriptionPlan plan, SubscriptionPlanDTO dto) {
        if (plan == null || dto == null) {
            return;
        }

        // Giữ nguyên mã định danh và mã gói sau khi gói đã được tạo.
        if (dto.getName() != null) {
            plan.setName(dto.getName());
        }
        plan.setDescription(dto.getDescription());
        if (dto.getDurationDays() != null) {
            plan.setDurationDays(dto.getDurationDays());
        }
        if (dto.getPrice() != null) {
            plan.setPrice(validatePrice(dto.getPrice()));
        }
        if (dto.getCurrency() != null) {
            plan.setCurrency(normalizeCurrency(dto.getCurrency()));
        }
        if (dto.getMaxBooksAllowed() != null) {
            plan.setMaxBooksAllowed(dto.getMaxBooksAllowed());
        }
        if (dto.getMaxDaysPerBook() != null) {
            plan.setMaxDaysPerBook(dto.getMaxDaysPerBook());
        }
        if (dto.getDisplayOrder() != null) {
            plan.setDisplayOrder(dto.getDisplayOrder());
        }
        // Không cho thay đổi trạng thái mở bán tại đây; giữ nguyên trạng thái hiện tại.
        if (dto.getIsFeatured() != null) {
            plan.setIsFeatured(dto.getIsFeatured());
        }
        plan.setBadgeText(dto.getBadgeText());
        plan.setAdminNotes(dto.getAdminNotes());
    }

    // Chuẩn hóa loại tiền về chữ in hoa và chỉ chấp nhận đồng Việt Nam.
    private String normalizeCurrency(String currency) {
        String normalized = currency == null || currency.isBlank()
                ? "VND"
                : currency.trim().toUpperCase(Locale.ROOT);
        if (!"VND".equals(normalized)) {
            throw new com.library.exception.InvalidRequestException(
                    "Tiền tệ của gói thành viên chỉ hỗ trợ VND.", "INVALID_SUBSCRIPTION_PLAN");
        }

        return normalized;
    }

    // Kiểm tra giá là số nguyên VND dương và không vượt giới hạn cho phép.
    private java.math.BigDecimal validatePrice(java.math.BigDecimal price) {
        if (price == null || price.signum() <= 0 || price.compareTo(new java.math.BigDecimal("99999999")) > 0
                || price.stripTrailingZeros().scale() > 0) {
            throw new com.library.exception.InvalidRequestException(
                    "Giá gói phải là số nguyên VND lớn hơn 0 và không vượt quá giới hạn cho phép.",
                    "INVALID_SUBSCRIPTION_PLAN");
        }

        return price;
    }
}
