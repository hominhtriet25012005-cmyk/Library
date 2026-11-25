package com.library.payload.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Điều kiện tìm kiếm, lọc, sắp xếp và phân trang danh sách đầu sách. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookSearchRequest {

    // Từ khóa tìm theo thông tin sách như tên, tác giả hoặc ISBN.
    private String searchTerm;

    // Chỉ lấy sách thuộc chủ đề có mã này.
    private Long genreId;

    // Nếu bật, chỉ lấy sách đang có bản sẵn để mượn.
    private Boolean availableOnly;

    // Nếu bật, chỉ lấy sách hiện không còn bản sẵn.
    private Boolean unavailableOnly;

    // Lọc theo trạng thái hiển thị/hoạt động của đầu sách.
    private Boolean active;

    // Số trang cần lấy, bắt đầu từ 0.
    private Integer page=0;

    // Số bản ghi tối đa trong một trang.
    private Integer size=20;

    // Tên trường dùng để sắp xếp kết quả.
    private String sortBy="createdAt";

    // Chiều sắp xếp: tăng dần hoặc giảm dần.
    private String sortDirection="DESC";
}
