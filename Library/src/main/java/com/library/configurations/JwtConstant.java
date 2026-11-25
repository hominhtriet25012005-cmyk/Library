package com.library.configurations;

/** Các tiền tố và tên header dùng chung khi đọc JWT từ HTTP request. */
final class JwtConstant {

    // Tên header HTTP chứa thông tin xác thực.
    static final String JWT_HEADER = "Authorization";

    // Tiền tố đứng trước JWT trong header Authorization.
    static final String BEARER_PREFIX = "Bearer ";

    // Không cho tạo đối tượng vì lớp chỉ chứa hằng số.
    private JwtConstant() {
    }
}
