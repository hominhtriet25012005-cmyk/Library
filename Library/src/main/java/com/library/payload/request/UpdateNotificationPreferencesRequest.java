package com.library.payload.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Các lựa chọn email người dùng gửi để cập nhật cài đặt thông báo. */
@Getter
@Setter
public class UpdateNotificationPreferencesRequest {

    // Chọn có nhận email nhắc trước hạn trả sách hay không.
    @NotNull(message = "Cần chọn nhận hoặc không nhận email nhắc hạn trả sách.")
    private Boolean emailDueReminder;

    // Chọn có nhận email cảnh báo sách quá hạn hay không.
    @NotNull(message = "Cần chọn nhận hoặc không nhận email cảnh báo quá hạn.")
    private Boolean emailOverdueAlert;

    // Chọn có nhận email cập nhật tình trạng đặt giữ sách hay không.
    @NotNull(message = "Cần chọn nhận hoặc không nhận email cập nhật đặt giữ.")
    private Boolean emailReservationUpdates;

    // Chọn có nhận email cập nhật về gói thành viên hay không.
    @NotNull(message = "Cần chọn nhận hoặc không nhận email cập nhật gói thành viên.")
    private Boolean emailMembershipUpdates;

    // Chọn có nhận email thông báo chung từ thư viện hay không.
    @NotNull(message = "Cần chọn nhận hoặc không nhận email thông báo chung.")
    private Boolean emailGeneralAnnouncements;

    // Chọn có nhận email báo cho Admin về yêu cầu trả sách hay không.
    @NotNull(message = "Cần chọn nhận hoặc không nhận email yêu cầu trả sách dành cho ADMIN.")
    private Boolean emailAdminReturnRequests;
}
