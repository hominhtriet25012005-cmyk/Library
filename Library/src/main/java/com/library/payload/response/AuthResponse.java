package com.library.payload.response;

import com.library.payload.dto.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Dữ liệu trả về sau khi đăng nhập hoặc đăng ký tài khoản thành công. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {

    // JWT mà giao diện gửi trong các request cần đăng nhập tiếp theo.
    private String jwt;

    // Nội dung thông báo kết quả xác thực.
    private String message;

    // Tiêu đề thông báo, nếu giao diện cần hiển thị riêng.
    private String title;

    // Thông tin tài khoản vừa đăng nhập hoặc đăng ký.
    private UserDTO user;
}
