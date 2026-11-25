package com.library.repository;

import com.library.model.UserNotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;

// Truy cập tùy chọn nhận thông báo qua email được lưu cho từng tài khoản.
public interface UserNotificationPreferenceRepository
        extends JpaRepository<UserNotificationPreference, Long> {
}
