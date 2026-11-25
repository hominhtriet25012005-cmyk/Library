package com.library.service;

public interface EmailService {

    // Gửi email đến địa chỉ nhận với tiêu đề và nội dung được cung cấp.
    void sendEmail(String to, String subject, String body);
}
