package com.library.payload.dto;

import lombok.*;

import java.time.LocalDateTime;

/** Dữ liệu một đầu sách người dùng đã lưu vào danh sách yêu thích. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistDTO {

    // Mã mục yêu thích.
    private Long id;

    // Mã tài khoản sở hữu mục yêu thích.
    private Long userId;

    // Tên người dùng, thường được bổ sung trong dữ liệu quản trị.
    private String userFullName;

    // Thông tin đầu sách được lưu, dùng lại cấu trúc BookDTO.
    private BookDTO book;

    // Thời điểm người dùng thêm sách vào danh sách yêu thích.
    private LocalDateTime addedAt;

    // Ghi chú cá nhân gắn với mục yêu thích.
    private String notes;
}
