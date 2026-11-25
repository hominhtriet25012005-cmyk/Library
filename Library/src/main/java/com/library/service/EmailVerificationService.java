package com.library.service;

import com.library.model.User;

public interface EmailVerificationService {

    // Phát hành mã xác minh cho tài khoản vừa được tạo.
    void issueForNewAccount(User user);

    // Yêu cầu gửi lại email xác minh theo địa chỉ email.
    void requestResend(String email);

    // Kiểm tra mã xác minh và trả về kết quả xác thực.
    boolean verify(String rawToken);
}
