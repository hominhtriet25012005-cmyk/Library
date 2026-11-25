package com.library.payload.dto;

import lombok.*;

/** Các lựa chọn của người dùng về việc nhận thông báo qua email. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreferencesDTO {
    // Bật hoặc tắt email nhắc trước hạn trả sách.
    private Boolean emailDueReminder;

    // Bật hoặc tắt email cảnh báo khi sách đã quá hạn.
    private Boolean emailOverdueAlert;

    // Bật hoặc tắt email cập nhật tình trạng đặt giữ sách.
    private Boolean emailReservationUpdates;

    // Bật hoặc tắt email cập nhật gói thành viên.
    private Boolean emailMembershipUpdates;

    // Bật hoặc tắt email thông báo chung từ thư viện.
    private Boolean emailGeneralAnnouncements;

    // Bật hoặc tắt email gửi cho Admin khi người dùng yêu cầu trả sách.
    private Boolean emailAdminReturnRequests;
}
