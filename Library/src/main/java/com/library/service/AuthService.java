package com.library.service;

import com.library.exception.UserException;
import com.library.payload.dto.UserDTO;
import com.library.payload.response.AuthResponse;

public interface AuthService {

    // Đăng nhập bằng email và mật khẩu, trả về JWT cùng thông tin tài khoản.
    AuthResponse login(String username, String password) throws UserException;

    // Tạo tài khoản bạn đọc và trả thông tin đăng nhập sau khi đăng ký.
    AuthResponse signup(UserDTO req) throws UserException;

    // Tạo mã đặt lại mật khẩu và gửi liên kết đến email của tài khoản.
    void createPasswordResetToken(String email) throws UserException;

    // Đổi mật khẩu bằng mã đặt lại còn hiệu lực.
    void resetPassword(String token, String newPassword) throws Exception;
}
