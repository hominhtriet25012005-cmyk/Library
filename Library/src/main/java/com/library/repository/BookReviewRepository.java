package com.library.repository;

import com.library.model.Book;
import com.library.model.BookReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookReviewRepository extends JpaRepository<BookReview, Long> {

    // Lấy các đánh giá đang hiển thị của một đầu sách theo từng trang.
    @Query("select r from BookReview r where r.book = :book and r.isActive = true")
    Page<BookReview> findActiveByBook(@Param("book") Book book, Pageable pageable);

    // Kiểm tra tài khoản đã từng có đánh giá cho đầu sách hay chưa.
    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    // Tìm đánh giá theo mã nếu đánh giá vẫn đang được bật.
    java.util.Optional<BookReview> findByIdAndIsActiveTrue(Long id);

    // Admin tìm đánh giá theo tài khoản, đầu sách và trạng thái; tải sẵn người viết và đầu sách.
    @EntityGraph(attributePaths = {"user", "book"})
    @Query("select r from BookReview r where (:userId is null or r.user.id = :userId) " +
            "and (:bookId is null or r.book.id = :bookId) " +
            "and (:active is null or r.isActive = :active)")
    Page<BookReview> searchAdminReviews(@Param("userId") Long userId,
                                        @Param("bookId") Long bookId,
                                        @Param("active") Boolean active, Pageable pageable);

    // Tìm và khóa đánh giá để tránh hai thao tác quản trị cập nhật cùng lúc.
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from BookReview r where r.id = :id")
    java.util.Optional<BookReview> findLockedById(@Param("id") Long id);
}
