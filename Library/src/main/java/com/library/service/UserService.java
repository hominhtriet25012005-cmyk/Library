package com.library.service;

import com.library.model.User;
import com.library.payload.dto.UserDTO;

import java.util.List;

public interface UserService {

    // Lấy tài khoản đang đăng nhập từ ngữ cảnh xác thực hiện tại.
    public User getCurrentUser();

    // Lấy hồ sơ an toàn của tài khoản đang đăng nhập.
    UserDTO getCurrentUserProfile();

    // Lấy danh sách tài khoản để quản trị viên quản lý.
    public List<UserDTO> getAllUsers();

    // Tìm tài khoản theo mã.
    User findById(Long id);
}
