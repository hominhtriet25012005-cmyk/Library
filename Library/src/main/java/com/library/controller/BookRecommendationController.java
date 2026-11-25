package com.library.controller;

import com.library.payload.response.BookRecommendationResponse;
import com.library.service.BookRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookRecommendationController {
    private final BookRecommendationService recommendationService;

    // Đường dẫn dưới /api/users yêu cầu đăng nhập theo SecurityConfig.
    // Luôn lấy tài khoản từ phiên xác thực, không nhận ID người dùng từ trình duyệt.
    @GetMapping("/api/users/me/book-recommendations")
    public List<BookRecommendationResponse> recommendations() {
        return recommendationService.recommend();
    }
}
