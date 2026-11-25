package com.library.repository;

import com.library.model.Wishlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    // Lấy danh sách sách yêu thích của người dùng theo từng trang.
    Page<Wishlist> findByUserId(Long userId, Pageable pageable);

    // Tìm mục yêu thích theo người dùng và đầu sách.
    Wishlist findByUserIdAndBookId(Long userId, Long bookId);

    // Kiểm tra người dùng đã thêm đầu sách vào danh sách yêu thích chưa.
    boolean existsByUserIdAndBookId(Long userId, Long bookId);
}
