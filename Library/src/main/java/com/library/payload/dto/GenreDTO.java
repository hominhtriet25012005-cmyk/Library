package com.library.payload.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/** Dữ liệu chủ đề kinh sách, gồm chủ đề cha, chủ đề con và số sách liên quan. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenreDTO {

    // Mã chủ đề.
    private Long id;

    // Mã định danh chủ đề, chỉ gồm chữ in hoa không dấu và dấu gạch dưới.
    @NotBlank(message = "Mã thể loại là bắt buộc.")
    @Size(min = 2, max = 50, message = "Mã thể loại phải có từ 2 đến 50 ký tự.")
    @Pattern(regexp = "^[A-Z_]+$", message = "Mã thể loại chỉ gồm chữ in hoa không dấu A–Z và dấu gạch dưới (_).")
    private String code;

    // Tên chủ đề hiển thị trên website.
    @NotBlank(message = "Tên thể loại là bắt buộc.")
    private String name;

    // Nội dung mô tả chủ đề.
    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự.")
    private String description;

    // Vị trí chủ đề trong danh sách hiển thị.
    @Min(value=0, message = "Thứ tự hiển thị không được là số âm.")
    private Integer displayOrder=0;

    // Cho biết chủ đề có đang được sử dụng và hiển thị hay không.
    private Boolean active;

    // Mã chủ đề cha; để trống nếu đây là chủ đề cấp cao nhất.
    private Long parentGenreId;

    // Tên chủ đề cha để hiển thị trong dữ liệu phản hồi.
    private String parentGenreName;

    // Danh sách chủ đề con.
    private List<GenreDTO> subGenre;

    // Số đầu sách đang được gắn trực tiếp với chủ đề.
    private Long bookCount;

    // Thời điểm chủ đề được tạo.
    private LocalDateTime createdAt;

    // Thời điểm chủ đề được cập nhật gần nhất.
    private LocalDateTime updatedAt;
}
