package com.library.configurations;

import io.jsonwebtoken.security.Keys;
import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/** Đọc và kiểm tra các thiết lập JWT từ nhóm cấu hình app.jwt. */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMs) {

    // Độ dài tối thiểu của khóa bí mật để ký JWT bằng HS256.
    private static final int MINIMUM_SECRET_BYTES = 32;

    // Thời hạn token tối thiểu, tính bằng mili giây.
    private static final long MINIMUM_EXPIRATION_MS = 60_000L;

    /** Kiểm tra khóa bí mật và thời hạn token ngay khi ứng dụng nạp cấu hình. */
    public JwtProperties {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "JWT_SECRET is required. Configure it in the runtime environment; do not commit it to source.");
        }
        if (secret.getBytes(StandardCharsets.UTF_8).length < MINIMUM_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET must contain at least 32 bytes for HS256.");
        }
        if (expirationMs < MINIMUM_EXPIRATION_MS) {
            throw new IllegalStateException("JWT_EXPIRATION_MS must be at least 60000 milliseconds.");
        }
    }

    /** Tạo khóa HMAC dùng để ký và kiểm tra chữ ký của JWT. */
    SecretKey signingKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
