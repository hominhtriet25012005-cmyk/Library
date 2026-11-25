package com.library.service.impl;

import com.library.domain.BookLoanStatus;
import com.library.domain.UserRole;
import com.library.exception.BookReviewException;
import com.library.mapper.BookReviewMapper;
import com.library.model.Book;
import com.library.model.BookReview;
import com.library.model.User;
import com.library.payload.dto.BookReviewDTO;
import com.library.payload.request.CreateReviewRequest;
import com.library.payload.request.UpdateReviewRequest;
import com.library.payload.response.PageResponse;
import com.library.repository.BookLoanRepository;
import com.library.repository.BookRepository;
import com.library.repository.BookReviewRepository;
import com.library.service.BookReviewService;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookReviewServiceImpl implements BookReviewService {

    private final BookReviewRepository bookReviewRepository;
    private final UserService userService;
    private final BookRepository bookRepository;
    private final BookReviewMapper bookReviewMapper;
    private final BookLoanRepository bookLoanRepository;

    @Override
    @Transactional(readOnly = true)
    // Kiểm tra quyền Admin và tìm đánh giá theo người viết, sách, trạng thái và phân trang.
    public PageResponse<BookReviewDTO> searchAdminReviews(Long userId, Long bookId, Boolean active,
                                                           int page, int size) throws Exception {
        requireAdmin();
        if ((userId != null && userId < 1) || (bookId != null && bookId < 1)) {
            throw new BookReviewException("Mã người dùng và mã sách phải là số dương.");
        }
        if (page < 0 || size < 1 || size > 100) {
            throw new BookReviewException("Số trang phải từ 0 trở lên và kích thước trang phải từ 1 đến 100.");
        }
        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        return convertToPageResponse(bookReviewRepository.searchAdminReviews(userId, bookId, active, pageable), true, null);
    }

    @Override
    @Transactional
    // Ẩn đánh giá khỏi giao diện công khai nhưng vẫn giữ bản ghi trong hệ thống.
    public BookReviewDTO hideReview(Long reviewId) throws Exception {
        requireAdmin();
        if (reviewId == null || reviewId < 1) {
            throw new BookReviewException("Mã đánh giá phải là số dương.");
        }
        BookReview review = bookReviewRepository.findLockedById(reviewId)
                .orElseThrow(() -> new BookReviewException("Không tìm thấy đánh giá.", org.springframework.http.HttpStatus.NOT_FOUND));
        if (Boolean.TRUE.equals(review.getIsActive())) {
            review.setIsActive(false);
            review = bookReviewRepository.save(review);
        }
        return bookReviewMapper.toDTO(review, true, null);
    }

    // Bảo đảm tài khoản hiện tại có vai trò quản trị viên trước khi kiểm duyệt đánh giá.
    private void requireAdmin() throws Exception {
        User user = userService.getCurrentUser();
        if (user == null || user.getRole() != UserRole.ROLE_ADMIN) {
            throw new AccessDeniedException("Admin role required for review moderation");
        }
    }

    @Override
    // Tạo đánh giá cho sách sau khi xác nhận người dùng đã hoàn tất mượn sách.
    public BookReviewDTO createReview(CreateReviewRequest request) throws Exception {

        // 1. Lấy thông tin người dùng đã đăng nhập
        User user = userService.getCurrentUser();

        // 2. Xác thực sự tồn tại của sách
        if (request.getBookId() == null) throw new BookReviewException("Mã sách là bắt buộc.");
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new BookReviewException("Không tìm thấy sách.", org.springframework.http.HttpStatus.NOT_FOUND));

        // 3. Kiểm tra xem người dùng đã đánh giá cuốn sách đó chưa
        if (bookReviewRepository.existsByUserIdAndBookId(user.getId(), book.getId())) {
            throw new BookReviewException("Bạn đã đánh giá cuốn sách này.");
        }

        // 4. Kiểm tra xem người dùng đã đọc cuốn sách đó chưa
        boolean hasReadBook = hasUserReadBook(user.getId(), book.getId());

        if (!hasReadBook) {
            throw new BookReviewException("Bạn chỉ có thể đánh giá sau khi ADMIN đã kiểm tra và kết thúc lượt mượn.");
        }

        // 5. Viết đánh giá
        BookReview bookReview = new BookReview();
        bookReview.setUser(user);
        bookReview.setBook(book);
        bookReview.setRating(request.getRating());
        bookReview.setReviewText(normalizeOptionalReviewText(request.getReviewText()));
        bookReview.setTitle(normalizeOptionalTitle(request.getTitle()));
        bookReview.setIsActive(true);
        bookReview.setAnonymous(Boolean.TRUE.equals(request.getAnonymous()));

        BookReview savedBookReview = bookReviewRepository.save(bookReview);

        return bookReviewMapper.toDTO(savedBookReview, false, user.getId());
    }

    @Override
    // Cho phép chủ sở hữu cập nhật nội dung, tiêu đề, số sao và lựa chọn ẩn danh.
    public BookReviewDTO updateReview(Long reviewId, UpdateReviewRequest request) throws Exception {

        // 1. Lấy thông tin người dùng đã đăng nhập
        User user = userService.getCurrentUser();

        // 2. Tìm bài đánh giá
        BookReview bookReview = bookReviewRepository.findByIdAndIsActiveTrue(reviewId)
                .orElseThrow(() -> new BookReviewException("Không tìm thấy đánh giá.", org.springframework.http.HttpStatus.NOT_FOUND));

        // 2. Kiểm tra xem người dùng đã đăng nhập có phải là chủ sở hữu của bài đánh giá hay không
        if (!bookReview.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("You can only update your own reviews");
        }

        // 3. Cập nhật đánh giá
        if (request.getAnonymous() != null) bookReview.setAnonymous(request.getAnonymous());
        bookReview.setReviewText(normalizeOptionalReviewText(request.getReviewText()));
        bookReview.setTitle(normalizeOptionalTitle(request.getTitle()));
        bookReview.setRating(request.getRating());

        BookReview savedBookReview = bookReviewRepository.save(bookReview);

        return bookReviewMapper.toDTO(savedBookReview, false, user.getId());
    }

    // Loại bỏ ký tự vô hình và khoảng trắng thừa; trả về không có giá trị nếu nội dung rỗng.
    private String normalizeOptionalReviewText(String reviewText) {
        if (reviewText == null) {
            return null;
        }
        String cleaned = reviewText.replaceAll("[\\u200B-\\u200D\\uFEFF]", "")
                .replaceAll("^[\\p{Z}\\s]+|[\\p{Z}\\s]+$", "");
        return cleaned.isEmpty() ? null : cleaned;
    }

    // Bỏ khoảng trắng thừa ở tiêu đề và chuyển tiêu đề rỗng thành không có giá trị.
    private String normalizeOptionalTitle(String title) {
        if (title == null) {
            return null;
        }
        String trimmed = title.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    // Xóa hẳn đánh giá của người dùng sau khi xác nhận quyền sở hữu.
    public void deleteReview(Long reviewId) throws Exception {
        User currentUser = userService.getCurrentUser();

        // 1. Tìm bài đánh giá
        BookReview bookReview = bookReviewRepository.findLockedById(reviewId)
                .orElseThrow(() -> new BookReviewException("Không tìm thấy đánh giá.", org.springframework.http.HttpStatus.NOT_FOUND));

        // 2. Kiểm tra xem người dùng hiện tại có phải là chủ sở hữu của bài đánh giá hay không
        if (!bookReview.getUser().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("You can only delete your own reviews");
        }


        if (!Boolean.TRUE.equals(bookReview.getIsActive())) {
            throw new BookReviewException("Đánh giá đã bị ẩn và không thể tự xóa.");
        }
        // USER xóa hẳn đánh giá của mình để có thể gửi đánh giá mới.
        // ADMIN ẩn đánh giá vẫn dùng hideReview và giữ lại bản ghi.
        bookReviewRepository.delete(bookReview);
    }

    @Override
    // Lấy các đánh giá đang hiển thị của sách theo trang và xác định người đang xem.
    public PageResponse<BookReviewDTO> getReviewsByBookId(Long id,
                                                          int page,
                                                          int size) throws Exception {

        if (page < 0 || size < 1 || size > 100) {
            throw new BookReviewException("Số trang phải từ 0 trở lên và kích thước trang phải từ 1 đến 100.");
        }

        Book book = bookRepository.findById(id).orElseThrow(
                () -> new BookReviewException("Không tìm thấy sách.", org.springframework.http.HttpStatus.NOT_FOUND)
        );

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        Page<BookReview> reviewPage = bookReviewRepository.findActiveByBook(book, pageable);

        Long viewerId = null;
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)) {
            User viewer = userService.getCurrentUser();
            if (viewer != null) viewerId = viewer.getId();
        }
        return convertToPageResponse(reviewPage, false, viewerId);
    }

    // Chuyển các đánh giá sang DTO theo chế độ công khai hoặc quản trị và đóng gói phân trang.
    private PageResponse<BookReviewDTO> convertToPageResponse(Page<BookReview> reviewPage, boolean adminView, Long viewerId) {

        List<BookReviewDTO> reviewDTOs = reviewPage.getContent()
                .stream()
                .map(review -> bookReviewMapper.toDTO(review, adminView, viewerId))
                .collect(Collectors.toList());

        return new PageResponse<>(
                reviewDTOs,
                reviewPage.getNumber(),
                reviewPage.getSize(),
                reviewPage.getTotalElements(),
                reviewPage.getTotalPages(),
                reviewPage.isLast(),
                reviewPage.isFirst(),
                reviewPage.isEmpty()
        );
    }

    // Kiểm tra người dùng đã có lượt mượn kết thúc bằng trạng thái đã trả, hư hỏng hoặc mất sách chưa.
    private boolean hasUserReadBook(Long userId, Long bookId) {
        return bookLoanRepository.existsByUserIdAndBookIdAndStatusIn(
                userId,
                bookId,
                List.of(BookLoanStatus.RETURNED, BookLoanStatus.DAMAGED, BookLoanStatus.LOST));
    }
}
