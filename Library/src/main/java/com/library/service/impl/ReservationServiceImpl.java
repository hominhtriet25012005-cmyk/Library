package com.library.service.impl;

import com.library.domain.ReservationStatus;
import com.library.domain.NotificationEventType;
import com.library.domain.UserRole;
import com.library.exception.ReservationException;
import com.library.exception.SubscriptionException;
import com.library.mapper.ReservationMapper;
import com.library.model.Book;
import com.library.model.Reservation;
import com.library.model.User;
import com.library.payload.dto.ReservationDTO;
import com.library.payload.request.CheckoutRequest;
import com.library.payload.request.ReservationRequest;
import com.library.payload.request.ReservationSearchRequest;
import com.library.payload.response.PageResponse;
import com.library.repository.BookLoanRepository;
import com.library.repository.BookRepository;
import com.library.repository.ReservationRepository;
import com.library.service.BookLoanService;
import com.library.service.NotificationPublisher;
import com.library.service.ReservationService;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class,
        isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
public class ReservationServiceImpl implements ReservationService {

    private final BookLoanRepository bookLoanRepository;
    private final UserService userService;
    private final BookRepository bookRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final BookLoanService bookLoanService;
    private final com.library.repository.UserRepository userRepository;
    private final com.library.service.SubscriptionService subscriptionService;
    private final ReservationLifecycleService reservationLifecycleService;
    private final NotificationPublisher notificationPublisher;
    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    // Bảo đảm người thao tác là chủ sở hữu yêu cầu hoặc quản trị viên.
    private void requireOwnerOrAdmin(Long ownerId) throws Exception {
        User actor = userService.getCurrentUser();
        if (actor.getRole() != UserRole.ROLE_ADMIN && !actor.getId().equals(ownerId)) {
            throw new org.springframework.security.access.AccessDeniedException("Reservation access denied");
        }
    }

    // Bảo đảm tài khoản hiện tại có quyền quản trị viên.
    private void requireAdmin() {
        try {
            if (userService.getCurrentUser().getRole() != UserRole.ROLE_ADMIN) {
                throw new org.springframework.security.access.AccessDeniedException("Admin access required");
            }
        } catch (org.springframework.security.access.AccessDeniedException error) {
            throw error;
        } catch (Exception error) {
            throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        }
    }

    // Khóa người mượn trước rồi khóa đầu sách, giống quy trình giao sách; mọi thay đổi hàng chờ đều khóa đầu sách.
    private Book lockBook(Long userId, Long bookId) throws ReservationException {
        userRepository.findLockedById(userId).orElseThrow(() -> new ReservationException("Không tìm thấy người dùng."));
        Book book = bookRepository.findLockedById(bookId)
                .orElseThrow(() -> new ReservationException("Không tìm thấy sách."));
        entityManager.refresh(book, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);

        return book;
    }

    // Tìm lượt đặt giữ và xác nhận người dùng hiện tại là chủ sở hữu.
    private Reservation ownedReservation(Long id) throws Exception {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationException("Không tìm thấy lượt đặt giữ."));
        requireOwnerOrAdmin(reservation.getUser().getId());
        lockBook(reservation.getUser().getId(), reservation.getBook().getId());
        entityManager.refresh(reservation, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);

        return reservation;
    }

    // Cập nhật thứ tự cho các lượt đặt giữ còn hiệu lực của đầu sách.
    private void reorderQueue(Long bookId) {
        int position = 1;
        for (Reservation queued : reservationRepository.findActiveQueue(bookId)) {
            queued.setQueuePosition(position++);
        }
    }

    int MAX_RESERVATIONS = 5;

    @Override
    // Tạo yêu cầu đặt giữ theo tài khoản đang đăng nhập.
    public ReservationDTO createReservation(ReservationRequest reservationRequest) throws Exception {

        User user = userService.getCurrentUser();

        return createReservationForUser(reservationRequest, user.getId());
    }

    @Override
    // Kiểm tra điều kiện và tạo yêu cầu đặt giữ cho người dùng được chỉ định.
    public ReservationDTO createReservationForUser(
            ReservationRequest reservationRequest, Long userId) throws Exception {

        requireOwnerOrAdmin(userId);
        Book book = lockBook(userId, reservationRequest.getBookId());
        boolean alreadyHasLoan = bookLoanRepository.hasActiveCheckout(userId, book.getId());
        if (alreadyHasLoan) {
            throw new ReservationException("Bạn đang mượn cuốn sách này.");
        }

        // 1. Xác nhận người dùng tồn tại.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ReservationException("Không tìm thấy người dùng."));

        // 2. Đầu sách đã được tìm và khóa ở bước trên; kiểm tra sách vẫn đang hoạt động.
        if (!Boolean.TRUE.equals(book.getActive())) {
            throw new ReservationException("Sách hiện không hoạt động.");
        }

        // 3. Không cho tạo thêm yêu cầu nếu người dùng đã có lượt đặt giữ đang hiệu lực.
        if (reservationRepository.hasActiveReservation(userId, book.getId())) {
            throw new ReservationException("Bạn đã đặt giữ cuốn sách này.");
        }

        // Đặt giữ là yêu cầu mượn theo hàng chờ; chỉ người đủ điều kiện mượn mới được tham gia.
        try {
            var membership = subscriptionService.getUsersActiveSubscription(userId);
            long occupied = bookLoanRepository.countActiveBookLoansByUser(userId)
                    + reservationRepository.countActiveReservationsByUser(userId);
            if (membership.getMaxBooksAllowed() == null || occupied >= membership.getMaxBooksAllowed()) {
                throw new ReservationException("Bạn đã đạt hạn mức sách đang mượn và yêu cầu đang hoạt động của gói.");
            }
            if (bookLoanRepository.countOverdueBookLoansByUser(userId, java.time.LocalDate.now()) > 0) {
                throw new ReservationException("Vui lòng trả sách quá hạn trước khi đăng ký mượn.");
            }
        } catch (SubscriptionException noActiveMembership) {
            throw new ReservationException(
                    "Bạn cần có gói thành viên đang hoạt động để đặt giữ sách.");
        }

        // 5. Kiểm tra giới hạn số lượt đặt giữ đang hoạt động của người dùng.
        long activeReservations = reservationRepository
                .countActiveReservationsByUser(userId);

        if (activeReservations >= MAX_RESERVATIONS) {
            throw new ReservationException("Bạn đã đạt giới hạn " + MAX_RESERVATIONS + " lượt đặt giữ.");
        }

        // 6. Tạo lượt đặt giữ mới và xếp vào cuối hàng chờ.
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setNotificationSent(false);
        reservation.setNotes(reservationRequest.getNotes());

        reorderQueue(book.getId());
        long pendingCount = reservationRepository.findActiveQueue(book.getId()).size();
        reservation.setQueuePosition((int) pendingCount + 1);

        Reservation savedReservation = reservationRepository.save(reservation);
        notificationPublisher.publish(
                user.getId(),
                null,
                NotificationEventType.RESERVATION_CREATED,
                "Đã tạo lượt đặt giữ",
                "Bạn đã vào hàng chờ sách “" + book.getTitle() + "” ở vị trí "
                        + savedReservation.getQueuePosition() + ".",
                "/user/my-reservations",
                "RESERVATION",
                savedReservation.getId(),
                null);

        reservationLifecycleService.activateNextPendingForBook(book.getId(), LocalDateTime.now());
        return reservationMapper.toDTO(savedReservation);
    }

    // Hủy lượt đặt giữ và trả bản đã giữ về kho nếu người dùng đã đến lượt nhận.
    @Override
    public ReservationDTO cancelReservation(Long reservationId) throws Exception {

        Reservation reservation = ownedReservation(reservationId);

        if (!reservation.canBeCancelled()) {
            throw new ReservationException(
                    "Không thể hủy lượt đặt giữ ở trạng thái hiện tại."
            );
        }

        if (reservation.getStatus() == ReservationStatus.AVAILABLE) {
            Book heldBook = reservation.getBook();
            heldBook.setAvailableCopies(heldBook.getAvailableCopies() + 1);
            bookRepository.saveAndFlush(heldBook);
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        LocalDateTime cancelledAt = LocalDateTime.now();
        reservation.setCancelledAt(cancelledAt);
        reservation.setQueuePosition(null);

        Reservation savedReservation = reservationRepository.save(reservation);
        Long actorId = userService.getCurrentUser().getId();
        notificationPublisher.publish(
                reservation.getUser().getId(),
                actorId,
                NotificationEventType.RESERVATION_CANCELLED,
                "Lượt đặt giữ đã bị hủy",
                "Lượt đặt giữ sách “" + reservation.getBook().getTitle() + "” đã bị hủy.",
                "/user/my-reservations",
                "RESERVATION",
                reservation.getId(),
                null);
        reservationLifecycleService.activateNextPendingForBook(
                reservation.getBook().getId(), cancelledAt);

        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    // Admin giao sách từ lượt đặt giữ đã sẵn sàng nhận.
    public ReservationDTO fulfillReservation(Long reservationId) throws Exception {
        requireAdmin();
        User admin = userService.getCurrentUser();
        Reservation reservation = ownedReservation(reservationId);

        if (reservation.getStatus() == ReservationStatus.FULFILLED) {
            return reservationMapper.toDTO(reservation);
        }
        if (reservation.getStatus() != ReservationStatus.AVAILABLE) {
            throw new ReservationException("Lượt đặt giữ hiện chưa sẵn sàng để nhận sách.");
        }
        if (reservation.getAvailableUntil() == null || reservation.hasExpired()) {
            throw new ReservationException("Thời hạn nhận sách của lượt đặt giữ đã hết.");
        }

        CheckoutRequest request = new CheckoutRequest();
        request.setBookId(reservation.getBook().getId());
        Integer maxDays = subscriptionService.getUsersActiveSubscription(
                reservation.getUser().getId()).getMaxDaysPerBook();
        if (maxDays == null || maxDays < 1) {
            throw new ReservationException("Giới hạn số ngày mượn theo gói thành viên không hợp lệ.");
        }
        // Lượt đặt giữ áp dụng hạn mượn theo gói; hạn mặc định của luồng giao sách thông thường không đổi.
        request.setCheckoutDays(Math.min(14, maxDays));
        request.setNotes("Quản trị viên đã xác nhận giao sách");

        // Bản sách đã được trừ khỏi số bản sẵn có khi yêu cầu chuyển sang trạng thái sẵn sàng nhận.
        bookLoanService.checkoutReservedBookForUser(
                reservation.getUser().getId(),
                request
        );

        LocalDateTime fulfilledAt = LocalDateTime.now();
        reservation.setStatus(ReservationStatus.FULFILLED);
        reservation.setFulfilledAt(fulfilledAt);
        reservation.setQueuePosition(null);
        Reservation savedReservation = reservationRepository.save(reservation);
        notificationPublisher.publish(
                reservation.getUser().getId(),
                admin.getId(),
                NotificationEventType.RESERVATION_FULFILLED,
                "Đã nhận sách đặt giữ",
                "Lượt đặt giữ sách “" + reservation.getBook().getTitle()
                        + "” đã được ADMIN hoàn tất và chuyển thành lượt mượn.",
                "/user/my-loans",
                "RESERVATION",
                reservation.getId(),
                null);
        reservationLifecycleService.activateNextPendingForBook(
                reservation.getBook().getId(), fulfilledAt);

        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    // Lấy các lượt đặt giữ của người dùng hiện tại theo bộ lọc.
    public PageResponse<ReservationDTO> getMyReservations(ReservationSearchRequest searchRequest) throws Exception {

        User user = userService.getCurrentUser();
        searchRequest.setUserId(user.getId());
        return queryReservations(searchRequest);
    }

    @Override
    // Tìm các lượt đặt giữ cho màn hình quản trị theo bộ lọc.
    public PageResponse<ReservationDTO> searchReservations(ReservationSearchRequest searchRequest) {
        requireAdmin();
        return queryReservations(searchRequest);
    }

    // Tạo truy vấn đặt giữ theo các điều kiện và phân trang đã chọn.
    private PageResponse<ReservationDTO> queryReservations(ReservationSearchRequest searchRequest) {
        Pageable pageable = createPageable(searchRequest);

        Page<Reservation> reservationPage = reservationRepository
                .searchReservationsWithFilters(
                searchRequest.getUserId(),
                searchRequest.getBookId(),
                searchRequest.getStatus(),
                searchRequest.getActiveOnly() != null ? searchRequest.getActiveOnly() : false,
                pageable
        );

        return buildPageResponse(reservationPage);
    }

    // Chuyển kết quả đặt giữ sang DTO và đóng gói thông tin phân trang.
    private PageResponse<ReservationDTO> buildPageResponse(Page<Reservation> reservationPage) {
        List<ReservationDTO> dtos = reservationPage.getContent().stream()
                .map(reservationMapper::toDTO)
                .toList();

        PageResponse<ReservationDTO> response = new PageResponse<>();
        response.setContent(dtos);
        response.setPageNumber(reservationPage.getNumber());
        response.setPageSize(reservationPage.getSize());
        response.setTotalElements(reservationPage.getTotalElements());
        response.setTotalPages(reservationPage.getTotalPages());
        response.setLast(reservationPage.isLast());

        return response;
    }

    // Kiểm tra số trang, kích thước trang và thứ tự sắp xếp.
    private Pageable createPageable(ReservationSearchRequest searchRequest) {
        if (searchRequest == null || searchRequest.getPage() < 0
                || searchRequest.getSize() < 1 || searchRequest.getSize() > 100
                || searchRequest.getSortBy() == null
                || !Set.of("id", "reservedAt", "availableAt", "queuePosition", "status")
                        .contains(searchRequest.getSortBy())
                || !("ASC".equalsIgnoreCase(searchRequest.getSortDirection())
                     || "DESC".equalsIgnoreCase(searchRequest.getSortDirection()))) {
            throw new IllegalArgumentException("Invalid reservation pagination or sorting");
        }
        Sort sort = "ASC".equalsIgnoreCase(searchRequest.getSortDirection())
                ? Sort.by(searchRequest.getSortBy()).ascending()
                : Sort.by(searchRequest.getSortBy()).descending();

        return PageRequest.of(
                searchRequest.getPage(),
                searchRequest.getSize(),
                sort
        );
    }
}
