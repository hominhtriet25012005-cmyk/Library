package com.library.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Entity lưu đầu sách người dùng đã thêm vào danh sách yêu thích. */
@Entity
@Table(name = "wishlists", uniqueConstraints = @UniqueConstraint(
        name = "uq_wishlists_user_book", columnNames = {"user_id", "book_id"}))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Wishlist {

    // Mã mục yêu thích, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tài khoản sở hữu mục yêu thích.
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Đầu sách được lưu vào danh sách yêu thích.
    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // Thời điểm người dùng thêm sách vào danh sách.
    @CreationTimestamp
    @Column(name = "added_at", nullable = false, updatable = false)
    private LocalDateTime addedAt;

    // Ghi chú riêng gắn với mục yêu thích, nếu có.
    @Column(length = 500)
    private String notes;
}
