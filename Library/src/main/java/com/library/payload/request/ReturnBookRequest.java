package com.library.payload.request;

import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Ghi chú tùy chọn người dùng gửi kèm yêu cầu trả sách. */
@Data
@NoArgsConstructor
public class ReturnBookRequest {

    // Nội dung người dùng muốn báo cho thư viện khi gửi yêu cầu trả sách.
    @Size(max = 500, message = "Ghi chú yêu cầu trả sách không được vượt quá 500 ký tự.")
    private String note;
}
