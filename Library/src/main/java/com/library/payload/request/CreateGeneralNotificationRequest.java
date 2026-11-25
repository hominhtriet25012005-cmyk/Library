package com.library.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Nội dung Admin gửi để tạo thông báo chung cho người dùng. */
@Data
public class CreateGeneralNotificationRequest {

    // Khóa duy nhất do bên gửi tạo để tránh tạo trùng một yêu cầu thông báo.
    @NotBlank(message = "Khóa yêu cầu là bắt buộc.")
    @Pattern(
            regexp = "[A-Za-z0-9_-]{8,80}",
            message = "Khóa yêu cầu chỉ được chứa chữ, số, dấu gạch ngang hoặc gạch dưới.")
    private String requestKey;

    // Tiêu đề hiển thị của thông báo.
    @NotBlank(message = "Tiêu đề thông báo là bắt buộc.")
    @Size(max = 200, message = "Tiêu đề thông báo không được vượt quá 200 ký tự.")
    private String title;

    // Nội dung chính của thông báo.
    @NotBlank(message = "Nội dung thông báo là bắt buộc.")
    @Size(max = 2000, message = "Nội dung thông báo không được vượt quá 2000 ký tự.")
    private String message;

    // Đường dẫn nội bộ để mở từ thông báo; có thể để trống.
    @Size(max = 500, message = "Đường dẫn thao tác không được vượt quá 500 ký tự.")
    @Pattern(
            regexp = "^$|^/(?!/).*$",
            message = "Đường dẫn thao tác phải là đường dẫn nội bộ bắt đầu bằng một dấu '/'.")
    private String actionUrl;

    // Nếu bật, gửi thêm thông báo qua email; mặc định chỉ tạo thông báo trong website.
    private boolean sendEmail;
}
