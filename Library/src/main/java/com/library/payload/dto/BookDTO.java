package com.library.payload.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dữ liệu đầu sách dùng khi tạo, cập nhật, tìm kiếm và trả thông tin sách. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookDTO {

    // Mã đầu sách trong hệ thống.
    private Long id;

    // Mã ISBN của đầu sách, nếu có.
    @Size(max = 20, message = "ISBN không được vượt quá 20 ký tự.")
    private String isbn;

    // Tên đầu sách.
    @NotBlank(message = "Bắt buộc phải có tiêu đề.")
    @Size(min = 1, max = 255, message = "Tiêu đề phải có độ dài từ 1 đến 255 ký tự.")
    private String title;

    // Tác giả hoặc người biên soạn được ghi nhận cho sách.
    @NotBlank(message = "Bắt buộc phải có tên tác giả.")
    @Size(min = 1, max = 255, message = "Tên tác giả phải có độ dài từ 1 đến 255 ký tự.")
    private String author;

    // Mã chủ đề mà đầu sách thuộc về.
    @NotNull(message = "Bắt buộc phải chọn thể loại.")
    private Long genreId;

    // Tên chủ đề, thường được điền trong dữ liệu phản hồi.
    private String genreName;

    // Mã chủ đề, thường được điền trong dữ liệu phản hồi.
    private String genreCode;

    // Tên nhà xuất bản.
    @Size(max = 100, message = "Tên nhà xuất bản không được vượt quá 100 ký tự.")
    private String publisher;

    // Ngày xuất bản đầy đủ, nếu hệ thống có thông tin này.
    private LocalDate publicationDate;

    // Năm xuất bản dùng khi không có ngày xuất bản đầy đủ.
    @Min(value = 1, message = "Năm xuất bản phải từ 1 đến 9999.")
    @Max(value = 9999, message = "Năm xuất bản phải từ 1 đến 9999.")
    private Integer publicationYear;

    // Ngôn ngữ của sách.
    @Size(max = 20, message = "Ngôn ngữ không được vượt quá 20 ký tự.")
    private String language;

    // Tổng số trang của sách.
    @Min(value = 1, message = "Số trang phải ít nhất là 1.")
    @Max(value = 50000, message = "Số trang không được vượt quá 50.000.")
    private Integer pages;

    // Nội dung giới thiệu hoặc mô tả sách.
    @Size(max = 2000, message = "Phần mô tả không được vượt quá 2000 ký tự.")
    private String description;

    // Tổng số bản sách thuộc đầu sách này trong kho.
    @Min(value = 0, message = "Tổng số bản sao không được là số âm.")
    @NotNull(message = "Bắt buộc phải có tổng số bản sao.")
    private Integer totalCopies;

    // Số bản hiện đang sẵn sàng để cho mượn.
    @Min(value = 0, message = "Số lượng bản sao hiện có không được là số âm.")
    @NotNull(message = "Bắt buộc phải có số lượng bản sao hiện có.")
    private Integer availableCopies;

    // Giá trị tham chiếu của đầu sách, dùng trong nghiệp vụ liên quan đến mất hoặc hư hỏng.
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá không thể là số âm.")
    @Digits(integer = 8, fraction = 2, message = "Giá phải có tối đa 8 chữ số phần nguyên và 2 chữ số thập phân.")
    private BigDecimal price;

    // Đường dẫn ảnh bìa của sách.
    @Size(max = 500, message = "URL hình ảnh không được vượt quá 500 ký tự.")
    private String coverImageUrl;

    // Cho biết người đang xem đã có lượt mượn đầu sách này hay chưa.
    private Boolean alreadyHaveLoan;

    // Cho biết người đang xem đã có lượt đặt giữ đầu sách này hay chưa.
    private Boolean alreadyHaveReservation;

    // Cho biết đầu sách đang được hiển thị và cho phép sử dụng hay không.
    private Boolean active;

    // Thời điểm đầu sách được tạo trong hệ thống.
    private LocalDateTime createdAt;

    // Thời điểm thông tin đầu sách được cập nhật gần nhất.
    private LocalDateTime updatedAt;
}
