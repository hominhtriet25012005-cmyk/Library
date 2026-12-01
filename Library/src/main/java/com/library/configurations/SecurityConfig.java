package com.library.configurations;

import jakarta.servlet.http.HttpServletRequest;
import com.library.service.impl.CustomUserServiceImplementation;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/** Cấu hình phân quyền HTTP, JWT, CORS và mã hóa mật khẩu cho Backend. */
@Configuration
@EnableConfigurationProperties({JwtProperties.class, ChatbotProperties.class})
public class SecurityConfig {

    // Tạo và kiểm tra JWT cho request đã đăng nhập.
    private final JwtProvider jwtProvider;

    // Tải tài khoản cùng quyền mới nhất từ hệ thống người dùng.
    private final CustomUserServiceImplementation userDetailsService;

    /** Khởi tạo cấu hình bảo mật với bộ xử lý JWT và dịch vụ tài khoản. */
    public SecurityConfig(JwtProvider jwtProvider, CustomUserServiceImplementation userDetailsService) {
        this.jwtProvider = jwtProvider;
        this.userDetailsService = userDetailsService;
    }

    /** Khai báo quy tắc truy cập API, xác thực JWT, CORS và mã hóa mật khẩu. */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .sessionManagement(management -> management.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                ))
                .authorizeHttpRequests(Authorize -> Authorize
                        // Cho phép PayOS gọi webhook và cho phép tải ảnh bìa công khai.
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/payments/webhook/payos").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/book-covers/**").permitAll()
                        // Chỉ Admin được xem danh sách người dùng.
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/users/list").hasRole("ADMIN")
                        .requestMatchers("/api/subscriptions/activate").denyAll()
                        // V1 chỉ cho phép Backend tạo phạt trong giao dịch ADMIN check-in.
                        // Chặn cả ADMIN gửi số tiền/loại phạt trực tiếp từ client.
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/fines", "/api/fines/").denyAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/fines/waive").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/fines", "/api/fines/").hasRole("ADMIN")
                        // Các API quản trị gói, thanh toán, đánh giá và nghiệp vụ tổng hợp chỉ dành cho Admin.
                        .requestMatchers("/api/subscriptions/admin", "/api/subscriptions/admin/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/payments", "/api/payments/").hasRole("ADMIN")
                        .requestMatchers("/api/subscription-plans/admin", "/api/subscription-plans/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/reviews/admin", "/api/reviews/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/book-loans/admin/**").hasRole("ADMIN")
                        // Thao tác check-in sách trả và các thao tác quản lý lượt mượn được giới hạn theo vai trò.
                        .requestMatchers(org.springframework.http.HttpMethod.POST,
                                "/api/book-loans/checkin").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.POST,
                                "/api/book-loans/*/return-request").hasRole("USER")
                        .requestMatchers(org.springframework.http.HttpMethod.POST,
                                "/api/book-loans/checkout/user/**", "/api/book-loans/search",
                                "/api/reservations/user/**", "/api/reservations/search",
                                "/api/reservations/*/fulfill").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/books/bulk", "/api/genres/create").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/books/**", "/api/genres/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/books/**", "/api/genres/**").hasRole("ADMIN")
                        // Tra cứu danh mục sách/chủ đề và đánh giá công khai không yêu cầu đăng nhập.
                        .requestMatchers(org.springframework.http.HttpMethod.GET,
                                "/api/books", "/api/books/*", "/api/books/stats",
                                "/api/genres", "/api/genres/*",
                                "/api/reviews/book/*").permitAll()
                        // API tìm kiếm sách công khai; các API còn lại dưới /api cần đăng nhập.
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/books/search").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/chatbot/availability").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/chatbot/message").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )
                // Xác thực JWT trước khi các bộ lọc xác thực HTTP tiêu chuẩn xử lý request.
                .addFilterBefore(new JwtValidator(jwtProvider, userDetailsService), BasicAuthenticationFilter.class)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors-> cors.configurationSource(corsConfigurationSource()))
                .build();
    }

    /** Khai báo nguồn gốc, phương thức và header được phép gọi API từ trình duyệt. */
    private CorsConfigurationSource corsConfigurationSource() {
        return new CorsConfigurationSource() {

            @Override
            public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                CorsConfiguration cfg = new CorsConfiguration();
                // Cho phép gửi cookie/credentials từ các địa chỉ giao diện đã khai báo.
                cfg.setAllowCredentials(true);
                cfg.setAllowedOrigins(
                        Arrays.asList(
                                "http://localhost:5173",
                                "https://support-trace-canister.ngrok-free.dev",
                                "https://library.com"
                        )
                );
                // Cho phép các phương thức HTTP và header cần thiết; trả Authorization về cho client.
                cfg.setAllowedMethods(Collections.singletonList("*"));
                cfg.setAllowedHeaders(Collections.singletonList("*"));
                cfg.setExposedHeaders(Collections.singletonList("Authorization"));
                cfg.setMaxAge(360L);

                return cfg;
            }
        };
    }

    /** Cung cấp bộ mã hóa BCrypt để lưu và kiểm tra mật khẩu tài khoản. */
    @Bean
    public PasswordEncoder passwordEncoder(){

        return new BCryptPasswordEncoder();
    }
}


