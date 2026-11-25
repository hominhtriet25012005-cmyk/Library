package com.library.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** Entity lưu đánh giá của người dùng cho một đầu sách trong bảng book_reviews. */
@Entity
@Table(name = "book_reviews", uniqueConstraints = @UniqueConstraint(
        name = "uq_book_reviews_user_book", columnNames = {"user_id", "book_id"}))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookReview {

    // Mã đánh giá, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản tạo đánh giá.
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Đầu sách được đánh giá.
    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // Số sao người dùng chấm.
    @Column(nullable = false)
    private Integer rating;

    // Nội dung nhận xét, có thể để trống.
    @Column(name = "review_text", length = 2000, nullable = true)
    private String reviewText;

    // Tiêu đề ngắn của đánh giá, nếu có.
    @Column(length = 200)
    private String title;

    // Cho biết tên người đánh giá có được ẩn khi hiển thị hay không.
    @Column(name = "is_anonymous", nullable = false)
    @Builder.Default
    private Boolean anonymous = false;

    // Cho biết đánh giá đang hiển thị; Admin có thể ẩn đánh giá.
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Thời điểm đánh giá được tạo.
    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    // Thời điểm đánh giá được sửa gần nhất.
    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
