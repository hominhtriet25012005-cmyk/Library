package com.library.payload.response;

import com.library.payload.dto.BookDTO;

/** Thông tin sách gợi ý và lý do lựa chọn để bạn đọc dễ hiểu. */
public record BookRecommendationResponse(BookDTO book, String reason) {
}
