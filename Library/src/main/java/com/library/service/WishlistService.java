package com.library.service;

import com.library.payload.dto.WishlistDTO;
import com.library.payload.response.PageResponse;

public interface WishlistService {

    // Thêm đầu sách vào danh sách yêu thích của người dùng hiện tại.
    WishlistDTO addToWishlist(Long bookId, String notes);

    // Xóa đầu sách khỏi danh sách yêu thích của người dùng hiện tại.
    void removeFromWishlist(Long bookId);

    // Lấy danh sách yêu thích của người dùng hiện tại theo trang.
    PageResponse<WishlistDTO> getMyWishlist(int page, int size);
}
