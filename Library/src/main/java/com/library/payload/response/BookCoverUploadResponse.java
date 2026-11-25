package com.library.payload.response;

/** Kết quả tải ảnh bìa sách, gồm địa chỉ và thông tin tệp đã nhận. */
public record BookCoverUploadResponse(
        /** Đường dẫn ảnh bìa để lưu vào thông tin đầu sách. */
        String imageUrl,
        /** Tên tệp ảnh được tải lên. */
        String filename,
        /** Kiểu nội dung MIME của tệp ảnh. */
        String contentType,
        /** Kích thước tệp ảnh tính bằng byte. */
        long size
) {
}
