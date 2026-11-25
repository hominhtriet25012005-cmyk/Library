package com.library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Entity lưu chủ đề kinh sách trong bảng genres, có thể phân cấp cha và con. */
@Entity
@Table(name = "genres")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Genre {

    // Mã chủ đề, được Database tự tăng.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã định danh duy nhất của chủ đề.
    @NotBlank(message = "Mã thể loại là bắt buộc.")
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    // Tên chủ đề hiển thị trên website.
    @NotBlank(message = "Tên thể loại là bắt buộc.")
    @Column(nullable = false, length = 100)
    private String name;

    // Nội dung mô tả chủ đề.
    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự.")
    @Column(length = 500)
    private String description;

    // Vị trí chủ đề trong danh sách hiển thị.
    @Min(value=0, message = "Thứ tự hiển thị không được là số âm.")
    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder=0;

    // Cho biết chủ đề có đang được sử dụng và hiển thị hay không.
    @Column(nullable = false)
    @Builder.Default
    private Boolean active=true;

    // Chủ đề cấp trên; để trống nếu đây là chủ đề gốc.
    @ManyToOne
    @JoinColumn(name = "parent_genre_id")
    private Genre parentGenre;

    // Danh sách các chủ đề con trực tiếp.
    @OneToMany(mappedBy = "parentGenre")
    @Builder.Default
    private List<Genre> subGenres = new ArrayList<Genre>();

    // Quan hệ danh sách đầu sách được để tắt; sách liên kết đến chủ đề qua trường genre.
    // @OneToMany(mappedBy = "genre", cascade = CascadeType.PERSIST)
    // private List<Book> books=new ArrayList<Book>();

    // Thời điểm tạo chủ đề.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm chủ đề được cập nhật gần nhất.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
