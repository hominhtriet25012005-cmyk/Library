package com.library.service.impl;

import com.library.configurations.JwtProvider;
import com.library.domain.UserRole;
import com.library.exception.InvalidCredentialsException;
import com.library.exception.UserException;
import com.library.mapper.UserMapper;
import com.library.model.PasswordResetToken;
import com.library.model.User;
import com.library.payload.dto.UserDTO;
import com.library.payload.response.AuthResponse;
import com.library.repository.PasswordResetTokenRepository;
import com.library.repository.UserRepository;
import com.library.service.AuthService;
import com.library.service.EmailService;
import com.library.service.EmailVerificationService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final UserMapper userMapper;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final CustomUserServiceImplementation customUserServiceImplementation;
    private final EmailService emailService;
    private final EmailVerificationService emailVerificationService;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Autowired
    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            UserMapper userMapper,
            PasswordResetTokenRepository passwordResetTokenRepository,
            CustomUserServiceImplementation customUserServiceImplementation,
            EmailService emailService,
            EmailVerificationService emailVerificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.userMapper = userMapper;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.customUserServiceImplementation = customUserServiceImplementation;
        this.emailService = emailService;
        this.emailVerificationService = emailVerificationService;
    }

    /** Hàm khởi tạo tương thích, dùng cho các nơi chỉ cần kiểm thử xác thực cục bộ. */
    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            UserMapper userMapper,
            PasswordResetTokenRepository passwordResetTokenRepository,
            CustomUserServiceImplementation customUserServiceImplementation,
            EmailService emailService) {
        this(userRepository, passwordEncoder, jwtProvider, userMapper, passwordResetTokenRepository,
                customUserServiceImplementation, emailService, null);
    }


    @Override
    // Đăng nhập, tạo JWT, cập nhật lần đăng nhập gần nhất và trả thông tin tài khoản.
    public AuthResponse login(String username, String password) throws UserException {

        // Bước 1: Kiểm tra email + password
        Authentication authentication = authenticate(username, password);


        // Bước 2: Đánh dấu user đã authenticated trong request hiện tại
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        // String role = authorities.iterator().next().getAuthority();

        // Bước 3:Tạo JWT
        String token = jwtProvider.generateToken(authentication);

        // Bước 4:Lấy Entity User từ database
        User user = userRepository.findByEmail(username);

        // Bước 5: Cập nhật thời gian login gần nhất
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        AuthResponse response = new AuthResponse();
        response.setTitle("Đăng nhập thành công");
        response.setMessage("Chào mừng bạn trở lại " + username);
        response.setJwt(token); // JWT frontend cần lưu để gọi API tiếp theo
        response.setUser(UserMapper.toDTO(user)); // Trả thông tin user an toàn

        return response;
    }

    // Đối chiếu email và mật khẩu với tài khoản đã lưu; từ chối nếu thông tin không khớp.
    private Authentication authenticate(String username, String password) {
        UserDetails userDetails;
        try {
            userDetails = customUserServiceImplementation.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            throw new InvalidCredentialsException();
        }

        if (userDetails == null || !passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new InvalidCredentialsException();
        }
        // password = password gốc frontend gửi
        //
        // userDetails.getPassword()
        // = hash BCrypt trong database
        //
        // matches() kiểm tra hai cái có khớp không

        return new UsernamePasswordAuthenticationToken(username,
                null, userDetails.getAuthorities());
        // Nếu đúng:
        // tạo Authentication chứa
        // email + quyền của user
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    // Tạo tài khoản bạn đọc mới, mã hóa mật khẩu, gửi yêu cầu xác minh email và cấp phiên đăng nhập.
    public AuthResponse signup(UserDTO req) throws UserException {
        User user = userRepository.findByEmail(req.getEmail()); // Kiểm tra xem email đã tồn tại trong database chưa

        if (user != null) {
            throw new UserException("Địa chỉ email này đã được đăng ký."); // Nếu đã có email → không cho đăng ký trùng
        }
        User createdUser = new User();  // Tạo User Entity mới

        createdUser.setEmail(req.getEmail());  // Lấy email frontend gửi lên

        // RẤT QUAN TRỌNG:
        // Không lưu password gốc.
        // BCrypt biến password thành chuỗi hash.
        createdUser.setPassword(passwordEncoder.encode(req.getPassword()));

        createdUser.setPhone(req.getPhone());  // Gán số điện thoại

        createdUser.setFullName(req.getFullName()); // Gán họ tên

        createdUser.setLastLogin(LocalDateTime.now());  // Hiện tại signup cũng được tính là lần login gần nhất

        // QUAN TRỌNG:
        // Backend tự gán ROLE_USER.
        // Không cho frontend tự gửi ROLE_ADMIN.
        createdUser.setRole(UserRole.ROLE_USER);

        User savedUser = userRepository.save(createdUser);  // INSERT user vào MySQL
        if (emailVerificationService != null) {
            emailVerificationService.issueForNewAccount(savedUser);
        }

        // Sau signup, tạo Authentication
        // Để xem user như đã đăng nhập

        Authentication auth = new UsernamePasswordAuthenticationToken(
                savedUser.getEmail(), null, java.util.List.of(
                        new org.springframework.security.core.authority.SimpleGrantedAuthority(savedUser.getRole().name())));

        // Đưa Authentication vào SecurityContext hiện tại
        SecurityContextHolder.getContext().setAuthentication(auth);

        String jwt = jwtProvider.generateToken(auth);  // Sinh JWT cho user vừa đăng ký

        AuthResponse response = new AuthResponse();
        response.setJwt(jwt); // Trả JWT về frontend
        response.setTitle("Chào mừng " + createdUser.getFullName());
        response.setMessage("Đăng ký thành công.");
        response.setUser(UserMapper.toDTO(savedUser));

        return response;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    // Tạo mã đặt lại mật khẩu có thời hạn và gửi liên kết đến email của tài khoản.
    public void createPasswordResetToken(String email) throws UserException {

        User user = userRepository.findByEmailForUpdate(email).orElse(null);

        // Duy trì phản hồi công khai giống hệt nhau đối với các địa chỉ đã biết và chưa biết.
        if (user == null) {
            return;
        }

        passwordResetTokenRepository.deleteByUserId(user.getId());

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(5))
                .build();

        passwordResetTokenRepository.save(resetToken);
        String resetLink = frontendUrl.replaceAll("/+$", "") + "/reset-password?token=" + token;
        String subject = "Yêu cầu đặt lại mật khẩu";
        String body = "Bạn đã yêu cầu đặt lại mật khẩu. Vui lòng sử dụng liên kết này (có hiệu lực trong 5 phút): "
                + "<a href=\"" + resetLink + "\">Đặt lại mật khẩu</a>";

        // Đã gửi email
        emailService.sendEmail(user.getEmail(), subject, body);
    }

    @org.springframework.transaction.annotation.Transactional(
            rollbackFor = Exception.class, noRollbackFor = UserException.class)
    // Kiểm tra mã đặt lại còn hiệu lực, cập nhật mật khẩu đã mã hóa và xóa mã đã dùng.
    public void resetPassword(String token, String newPassword) throws UserException {
        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
            throw new UserException("Mã đặt lại mật khẩu và mật khẩu mới là bắt buộc.");
        }
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenForUpdate(token)
                .orElseThrow(
                        () -> new UserException("Mã đặt lại mật khẩu không hợp lệ hoặc đã hết hạn.")
                );

        if (resetToken.isExpired()) {
            passwordResetTokenRepository.delete(resetToken);
            throw new UserException("Mã đặt lại mật khẩu không hợp lệ hoặc đã hết hạn.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        passwordResetTokenRepository.delete(resetToken);
    }
}
