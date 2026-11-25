package com.library.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Dữ liệu phân trang dùng chung cho API trả về nhiều bản ghi. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResponse<T> {

    // Các bản ghi của trang hiện tại.
    private List<T> content;

    // Số thứ tự trang hiện tại, bắt đầu từ 0.
    private int pageNumber;

    // Số bản ghi tối đa trong một trang.
    private int pageSize;

    // Tổng số bản ghi khớp với điều kiện tìm kiếm.
    private long totalElements;

    // Tổng số trang có thể truy cập.
    private int totalPages;

    // Cho biết đây có phải trang cuối cùng hay không.
    private boolean last;

    // Cho biết đây có phải trang đầu tiên hay không.
    private boolean first;

    // Cho biết trang hiện tại không có bản ghi nào hay không.
    private boolean empty;
}
