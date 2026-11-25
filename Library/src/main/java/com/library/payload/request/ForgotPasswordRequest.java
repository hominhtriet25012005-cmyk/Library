package com.library.payload.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Email người dùng nhập để yêu cầu gửi hướng dẫn đặt lại mật khẩu. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForgotPasswordRequest {

    // Email gắn với tài khoản cần đặt lại mật khẩu.
    @NotBlank(message = "Cần có email")
    @Email(message = "Email không hợp lệ")
    @Size(max = 255, message = "Email không được vượt quá 255 ký tự")
    private String email;
}
