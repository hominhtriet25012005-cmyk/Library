package com.library.configurations;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Bộ lọc đọc JWT mỗi request và thiết lập danh tính đã xác thực cho Spring Security. */
public class JwtValidator extends OncePerRequestFilter {

    // Thành phần đọc và xác thực chữ ký, thời hạn của JWT.
    private final JwtProvider jwtProvider;

    // Thành phần tải tài khoản và quyền hiện tại từ Backend.
    private final UserDetailsService userDetailsService;

    /** Khởi tạo bộ lọc với dịch vụ xử lý JWT và tải thông tin tài khoản. */
    public JwtValidator(JwtProvider jwtProvider, UserDetailsService userDetailsService) {
        this.jwtProvider = jwtProvider;
        this.userDetailsService = userDetailsService;
    }

    /** Bỏ qua webhook PayOS để webhook không cần JWT của người dùng. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "POST".equals(request.getMethod())
                && "/api/payments/webhook/payos".equals(request.getServletPath());
    }

    /** Đọc Bearer token, xác thực người dùng và chuyển request tiếp theo trong chuỗi lọc. */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader(JwtConstant.JWT_HEADER);
        if (authorization == null || authorization.isBlank()) {
            filterChain.doFilter(request, response);

            return;
        }

        try {
            if (!authorization.startsWith(JwtConstant.BEARER_PREFIX)
                    || authorization.length() <= JwtConstant.BEARER_PREFIX.length()) {
                throw new IllegalArgumentException("Invalid bearer token");
            }

            String email = jwtProvider.getEmailFromJwtToken(authorization);
            UserDetails currentUser = userDetailsService.loadUserByUsername(email);
            var authentication = new UsernamePasswordAuthenticationToken(
                    currentUser,
                    null,
                    currentUser.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception exception) {
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Mã xác thực không hợp lệ hoặc đã hết hạn.");

            return;
        }
        filterChain.doFilter(request, response);
    }
}
