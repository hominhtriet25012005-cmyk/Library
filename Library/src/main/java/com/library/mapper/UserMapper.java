package com.library.mapper;

import com.library.model.User;
import com.library.payload.dto.UserDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserMapper {

    // Chuyển hồ sơ tài khoản thành dữ liệu trả về; không đưa mật khẩu vào DTO.
    public static UserDTO toDTO(User user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setEmail(user.getEmail());
        userDTO.setFullName(user.getFullName());
        userDTO.setPhone(user.getPhone());
        userDTO.setLastLogin(user.getLastLogin());
        userDTO.setRole(user.getRole());
        userDTO.setVerified(Boolean.TRUE.equals(user.getVerified()));

        return userDTO;
    }

    // Chuyển danh sách tài khoản thành danh sách dữ liệu trả về.
    public static List<UserDTO> toDTOList(List<User> users) {
        return users.stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }

    // Chuyển tập hợp tài khoản thành tập hợp dữ liệu trả về.
    public static Set<UserDTO> toDTOSet(Set<User> users) {

        return users.stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toSet());
    }

    // Tạo đối tượng tài khoản từ dữ liệu nhận được, gồm thông tin đăng nhập và hồ sơ.
    public static User toEntity(UserDTO userDTO) {
        User createdUser = new User();
        createdUser.setEmail(userDTO.getEmail());
        createdUser.setPassword(userDTO.getPassword());
        createdUser.setCreatedAt(LocalDateTime.now());
        createdUser.setPhone(userDTO.getPhone());
        createdUser.setFullName(userDTO.getFullName());
        createdUser.setRole(userDTO.getRole());

        return createdUser;
    }
}
