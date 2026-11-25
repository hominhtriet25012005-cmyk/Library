package com.library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Entity ánh xạ một đầu sách với bảng books trong Database. */
@Entity
@Table(name = "books")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Book {

    // Mã đầu sách, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã ISBN, nếu có; mỗi mã ISBN chỉ thuộc một đầu sách.
    @Column(unique = true, length = 20)
    private String isbn;

    // Tên đầu sách.
    @Column(nullable = false)
    private String title;

    // Tác giả hoặc người biên soạn.
    @Column(nullable = false)
    private String author;

    // Chủ đề kinh sách mà đầu sách thuộc về.
    @JoinColumn(name = "genre_id", nullable = false)
    @ManyToOne(optional = false)
    private Genre genre;

    // Nhà xuất bản.
    @Column(length = 100)
    private String publisher;

    // Ngày xuất bản đầy đủ, nếu có.
    @Column(name = "publication_date")
    private LocalDate publishedDate;

    // Năm xuất bản; được lưu bằng kiểu số nhỏ trong Database.
    @JdbcTypeCode(Types.SMALLINT)
    @Column(name = "publication_year")
    private Integer publicationYear;

    // Ngôn ngữ của sách.
    @Column(length = 20)
    private String language;

    // Tổng số trang.
    private Integer pages;

    // Nội dung giới thiệu hoặc mô tả đầu sách.
    @Column(length = 2000)
    private String description;

    // Tổng số bản thuộc đầu sách này trong kho.
    @Column(name = "total_copies", nullable = false)
    @Builder.Default
    private Integer totalCopies = 0;

    // Số bản hiện có thể cấp cho người mượn hoặc người đặt giữ.
    @Column(name = "available_copies", nullable = false)
    @Builder.Default
    private Integer availableCopies = 0;

    // Giá trị tham chiếu của sách, dùng trong nghiệp vụ liên quan đến mất hoặc hư hỏng.
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    // Đường dẫn ảnh bìa.
    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    // Cho biết đầu sách có đang được hiển thị và sử dụng hay không.
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    // Thời điểm tạo bản ghi; Hibernate tự gán khi thêm mới.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm cập nhật gần nhất; Hibernate tự cập nhật.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Kiểm tra số bản sẵn có không vượt quá tổng số bản. */
    @AssertTrue(message = "Số lượng bản hiện có không được vượt quá tổng số bản.")
    public boolean isAvailableCopiesValid() {
        if(totalCopies==null || availableCopies==null){
            return true;
        }
        return availableCopies<=totalCopies;
    }
}
