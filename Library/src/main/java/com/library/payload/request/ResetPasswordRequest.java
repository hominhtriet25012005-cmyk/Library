package com.library.payload.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Mã đặt lại và mật khẩu mới do người dùng gửi để đổi mật khẩu. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordRequest {

    // Mã xác thực được gửi trong email đặt lại mật khẩu.
    @NotBlank(message = "Cần có mã thông báo đặt lại")
    @Size(max = 255, message = "Mã đặt lại không được vượt quá 255 ký tự")
    private String token;

    // Mật khẩu mới cần đặt cho tài khoản.
    @NotBlank(message = "Cần có mật khẩu")
    @Size(min = 8, max = 72, message = "Mật khẩu phải có từ 8 đến 72 ký tự.")
    private String password;
}
