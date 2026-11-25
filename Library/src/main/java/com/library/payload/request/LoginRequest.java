package com.library.payload.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Thông tin đăng nhập mà người dùng gửi đến hệ thống. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

    // Email hoặc tên đăng nhập của tài khoản.
    @NotNull(message = "Bắt buộc phải nhập tên người dùng hoặc email.")
    private String email;

    // Mật khẩu của tài khoản.
    @NotNull(message = "Yêu cầu nhập mật khẩu.")
    private String password;
}
