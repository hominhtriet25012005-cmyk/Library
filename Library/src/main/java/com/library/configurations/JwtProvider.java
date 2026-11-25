package com.library.configurations;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.Set;
import java.util.TreeSet;

/** Tạo JWT và đọc các thông tin đã được xác thực từ token. */
@Service
public class JwtProvider {

    // Cấu hình chứa khóa ký và thời hạn JWT.
    private final JwtProperties properties;

    // Đồng hồ dùng để lấy thời điểm phát hành và hết hạn token.
    private final Clock clock;

    /** Khởi tạo bộ xử lý JWT cùng cấu hình và đồng hồ UTC. */
    public JwtProvider(JwtProperties properties) {
        this.properties = properties;
        this.clock = Clock.systemUTC();
    }

    /** Tạo JWT cho tài khoản đã được Spring Security xác thực. */
    public String generateToken(Authentication authentication) {
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plusMillis(properties.expirationMs());

        return Jwts.builder()
                .subject(authentication.getName())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .claim("email", authentication.getName())

                // Chỉ dành cho siêu dữ liệu tương thích.
                // Thông tin ủy quyền được tải lại từ MySQL theo từng yêu cầu.
                .claim("authorities", populateAuthorities(authentication.getAuthorities()))
                .signWith(properties.signingKey())
                .compact();
    }

    /** Đọc email/tên tài khoản từ subject của JWT, có hỗ trợ token cũ chỉ có claim email. */
    public String getEmailFromJwtToken(String token) {
        Claims claims = parseClaims(token);
        String subject = claims.getSubject();
        if (subject != null && !subject.isBlank()) {

            return subject;
        }
        Object legacyEmail = claims.get("email");
        if (legacyEmail == null || legacyEmail.toString().isBlank()) {
            throw new IllegalArgumentException("JWT does not contain a subject");
        }

        return legacyEmail.toString();
    }

    /** Kiểm tra chữ ký và thời hạn token rồi trả về các claim bên trong. */
    Claims parseClaims(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("JWT is required");
        }
        String rawToken = token.startsWith(JwtConstant.BEARER_PREFIX)
                ? token.substring(JwtConstant.BEARER_PREFIX.length())
                : token;
        if (rawToken.isBlank()) {
            throw new IllegalArgumentException("JWT is required");
        }

        return Jwts.parser()
                .verifyWith(properties.signingKey())
                .build()
                .parseSignedClaims(rawToken)
                .getPayload();
    }

    /** Gom các quyền của tài khoản thành chuỗi để lưu làm siêu dữ liệu trong JWT. */
    private String populateAuthorities(Collection<? extends GrantedAuthority> authorities) {
        Set<String> values = new TreeSet<>();
        for (GrantedAuthority authority : authorities) {
            values.add(authority.getAuthority());
        }

        return String.join(",", values);
    }
}
