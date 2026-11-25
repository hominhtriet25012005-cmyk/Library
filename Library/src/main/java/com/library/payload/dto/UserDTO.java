package com.library.payload.dto;

import com.library.domain.UserRole;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/** Dữ liệu tài khoản dùng trong đăng ký, đăng nhập và quản lý thông tin người dùng. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {

    // Mã tài khoản.
    private Long id;

    // Địa chỉ email đăng nhập; phải đúng định dạng và không được để trống.
    @NotBlank(message = "Cần có địa chỉ email.")
    @Email(message = "Địa chỉ email không hợp lệ.")
    @Size(max = 255, message = "Địa chỉ email không được vượt quá 255 ký tự.")
    private String email;

    // Mật khẩu nhận từ yêu cầu; chỉ dùng khi ghi dữ liệu và không trả về trong phản hồi.
    @NotBlank(message = "Yêu cầu nhập mật khẩu.")
    @Size(min = 8, max = 72, message = "Mật khẩu phải có từ 8 đến 72 ký tự.")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude
    private String password;

    // Số điện thoại liên hệ của người dùng.
    @Size(max = 30, message = "Số điện thoại không được vượt quá 30 ký tự.")
    private String phone;

    // Họ và tên hiển thị của người dùng.
    @NotBlank(message = "Họ và tên là bắt buộc.")
    @Size(max = 255, message = "Họ và tên không được vượt quá 255 ký tự.")
    private String fullName;

    // Vai trò tài khoản, dùng để phân quyền trong hệ thống.
    private UserRole role;

    // Tên đăng nhập nếu có thiết lập riêng ngoài email.
    private String username;

    // Thời điểm đăng nhập gần nhất.
    private LocalDateTime lastLogin;

    // Trạng thái xác minh email; chỉ được trả về, không nhận giá trị sửa từ yêu cầu.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean verified;
}
