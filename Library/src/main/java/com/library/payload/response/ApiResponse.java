package com.library.payload.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Cấu trúc phản hồi chung cho API, gồm thông báo, kết quả và mã lỗi nếu có. */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {

    // Nội dung phản hồi hoặc giải thích lỗi.
    private String message;

    // Cho biết thao tác thành công hay thất bại.
    private Boolean status;

    // Mã lỗi để giao diện phân biệt và xử lý từng trường hợp.
    private String errorCode;

    /** Tạo phản hồi chỉ gồm thông báo và trạng thái. */
    public ApiResponse(String message, Boolean status) {
        this(message, status, null);
    }

    /** Tạo phản hồi gồm thông báo, trạng thái và mã lỗi tùy chọn. */
    public ApiResponse(String message, Boolean status, String errorCode) {
        this.message = message;
        this.status = status;
        this.errorCode = errorCode;
    }
}
