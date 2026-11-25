package com.library.controller;

import com.library.payload.dto.UserDTO;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private  final UserService userService;

    // Lấy danh sách tài khoản để quản trị viên quản lý người dùng.
    @GetMapping("/list")
    public ResponseEntity<List<UserDTO>> getAllUsers() {

        return ResponseEntity.ok(
                userService.getAllUsers()
        );
    }

    // Lấy hồ sơ của tài khoản đang đăng nhập dựa trên mã đăng nhập.
    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getUserProfile() {

        return ResponseEntity.ok(
                userService.getCurrentUserProfile()
        );
    }


}
