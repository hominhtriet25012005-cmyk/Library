package com.library.service.impl;

import com.library.domain.BookLoanStatus;
import com.library.domain.BookLoanType;
import com.library.domain.BookDamageLevel;
import com.library.domain.FineStatus;
import com.library.domain.FineType;
import com.library.domain.NotificationEventType;
import com.library.domain.UserRole;
import com.library.exception.BookException;
import com.library.support.PaginationRules;
import com.library.mapper.BookLoanMapper;
import com.library.model.Book;
import com.library.model.BookLoan;
import com.library.model.Fine;
import com.library.model.User;
import com.library.payload.dto.BookLoanDTO;
import com.library.payload.dto.SubscriptionDTO;
import com.library.payload.request.*;
import com.library.payload.response.PageResponse;
import com.library.payload.response.CheckinFinePreviewResponse;
import com.library.repository.BookLoanRepository;
import com.library.repository.BookRepository;
import com.library.repository.FineRepository;
import com.library.service.BookLoanService;
import com.library.service.NotificationPublisher;
import com.library.service.SubscriptionService;
import com.library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@org.springframework.transaction.annotation.Transactional(
        rollbackFor = Exception.class, isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
public class BookLoanServiceImpl implements BookLoanService {

    private static final Set<String> BOOK_LOAN_SORT_FIELDS = Set.of(
            "id", "createdAt", "checkoutDate", "dueDate", "returnDate", "status");

    private final BookLoanRepository bookLoanRepository;
    private final UserService userService;
    private final SubscriptionService subscriptionService;
    private final BookRepository bookRepository;
    private final BookLoanMapper bookLoanMapper;
    private final com.library.repository.UserRepository userRepository;
    private final ReservationLifecycleService reservationLifecycleService;
    private final FineRepository fineRepository;
    private final NotificationPublisher notificationPublisher;
    @org.springframework.beans.factory.annotation.Value("${app.fines.overdue-daily-rate:5000}")
    private long overdueDailyRate = 5_000L;
    @org.springframework.beans.factory.annotation.Value("${app.fines.light-damage-rate:0.25}")
    private BigDecimal lightDamageRate = new BigDecimal("0.25");
    @org.springframework.beans.factory.annotation.Value("${app.fines.severe-damage-rate:0.75}")
    private BigDecimal severeDamageRate = new BigDecimal("0.75");
    @org.springframework.beans.factory.annotation.Value("${app.fines.loss-processing-fee:20000}")
    private long lossProcessingFee = 20_000L;
    @org.springframework.beans.factory.annotation.Value("${app.fines.default-reference-price:100000}")
    private long defaultReferencePrice = 100_000L;
    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    // Bảo đảm người thao tác là chủ sở hữu lượt mượn hoặc là quản trị viên.
    private void requireOwnerOrAdmin(Long ownerId) throws Exception {
        User actor = userService.getCurrentUser();
        if (actor.getRole() != com.library.domain.UserRole.ROLE_ADMIN
                && !java.util.Objects.equals(actor.getId(), ownerId)) {
            throw new org.springframework.security.access.AccessDeniedException("Loan access denied");
        }
    }

    // Bảo đảm tài khoản hiện tại có quyền quản trị viên.
    private void requireAdmin() throws Exception {
        if (userService.getCurrentUser().getRole() != com.library.domain.UserRole.ROLE_ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Admin access required");
        }
    }

    // Tìm và khóa đầu sách để thao tác số lượng bản không bị chồng lấn.
    private Book lockedBook(Long id) throws BookException {
        if (id == null) throw new BookException("Thiếu mã sách.");
        Book book = bookRepository.findLockedById(id).orElseThrow(() -> new BookException("Không tìm thấy sách."));

        // Người gọi có thể đã tải thực thể đó trước khi chờ khóa hàng.
        entityManager.refresh(book, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        return book;
    }

    // Tìm và khóa lượt mượn, đồng thời xác nhận người dùng hiện tại là chủ lượt mượn.
    private BookLoan ownedLockedLoan(Long id) throws Exception {
        if (id == null) throw new BookException("Thiếu mã lượt mượn.");
        BookLoan loan = bookLoanRepository.findLockedById(id).orElseThrow(() -> new BookException("Không tìm thấy lượt mượn."));
        entityManager.refresh(loan, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        requireOwnerOrAdmin(loan.getUser().getId());
        return loan;
    }

    // Tìm và khóa lượt mượn đang có yêu cầu trả hợp lệ.
    private BookLoan returnRequestLoan(Long id) throws Exception {
        if (id == null) throw new BookException("Thiếu mã lượt mượn.");
        BookLoan loan = bookLoanRepository.findLockedById(id)
                .orElseThrow(() -> new BookException("Không tìm thấy lượt mượn."));
        entityManager.refresh(loan, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        User actor = userService.getCurrentUser();
        if (actor.getRole() != com.library.domain.UserRole.ROLE_USER
                || !java.util.Objects.equals(actor.getId(), loan.getUser().getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Bạn không có quyền gửi yêu cầu trả cho lượt mượn này.");
        }
        return loan;
    }

    @Override
    // Tạo lượt mượn theo tài khoản đang đăng nhập.
    public BookLoanDTO checkoutBook(CheckoutRequest checkoutRequest) throws Exception {

        User user = userService.getCurrentUser();

        return checkoutBookForUser(user.getId(),checkoutRequest);
    }

    @Override
    // Tạo lượt mượn cho người dùng được chỉ định, có thể từ yêu cầu đặt giữ.
    public BookLoanDTO checkoutBookForUser(Long userId, CheckoutRequest checkoutRequest) throws Exception {
        throw new BookException("Vui lòng tạo yêu cầu mượn; ADMIN chỉ giao sách từ yêu cầu sẵn sàng nhận.");
    }

    @Override
    // Giao sách cho người dùng từ lượt đặt giữ đang đến lượt nhận.
    public BookLoanDTO checkoutReservedBookForUser(Long userId, CheckoutRequest checkoutRequest) throws Exception {
        if (userService.getCurrentUser().getRole() != com.library.domain.UserRole.ROLE_ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Chỉ ADMIN được xác nhận giao sách.");
        }
        return checkoutBookForUser(userId, checkoutRequest, true);
    }

    // Tạo lượt mượn cho người dùng được chỉ định, có thể từ yêu cầu đặt giữ.
    private BookLoanDTO checkoutBookForUser(
            Long userId, CheckoutRequest checkoutRequest, boolean reservationFulfillment) throws Exception {

        // 1. Xác thực sự tồn tại của người dùng
        requireOwnerOrAdmin(userId);

        // Kiểm tra số lượng sách được phép mượn cho người mượn này theo thứ tự, bao gồm cả các cuốn sách khác nhau.
        User user = userRepository.findLockedById(userId).orElseThrow(() -> new BookException("Không tìm thấy người dùng."));

        // 2. Xác thực người dùng có gói đăng ký đang hoạt động.
        SubscriptionDTO subscription = subscriptionService
                .getUsersActiveSubscription(user.getId());
        Integer days = checkoutRequest.getCheckoutDays();
        if (days == null || days < 1 || days > subscription.getMaxDaysPerBook()) {
            throw new BookException("Số ngày mượn không hợp lệ hoặc vượt quá giới hạn của gói thành viên.");
        }
        if (checkoutRequest.getNotes() != null && checkoutRequest.getNotes().length() > 500) {
            throw new BookException("Ghi chú lượt mượn không được vượt quá 500 ký tự.");
        }

        //  3. Xác thực rằng cuốn sách tồn tại và có sẵn.
        Book book = lockedBook(checkoutRequest.getBookId());

        if (reservationFulfillment) {
            var heldRequests = entityManager.createQuery(
                    "select r from Reservation r where r.user.id = :userId and r.book.id = :bookId "
                            + "and r.status = :status and r.availableUntil > :now",
                    com.library.model.Reservation.class)
                    .setParameter("userId", userId)
                    .setParameter("bookId", book.getId())
                    .setParameter("status", com.library.domain.ReservationStatus.AVAILABLE)
                    .setParameter("now", LocalDateTime.now())
                    .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                    .getResultList();
            if (heldRequests.size() != 1) {
                throw new BookException("Cần đúng một yêu cầu sẵn sàng nhận còn hiệu lực để giao sách.");
            }
        }

        if (!book.getActive()) {
            throw new BookException("Sách không ở trạng thái hoạt động.");
        }
        if (!reservationFulfillment && book.getAvailableCopies() <= 0) {
            throw new BookException("Sách không có sẵn.");
        }
        if (!reservationFulfillment
                && reservationLifecycleService.hasAvailableReservationForBook(book.getId())) {
            throw new BookException("Sách đã được đặt giữ và đang chờ nhận.");
        }

        //  4. Kiểm tra xem người dùng đã mượn cuốn sách này chưa.
        if (bookLoanRepository.hasActiveCheckout(userId, book.getId())) {
            throw new BookException("Cuốn sách này hiện đang được mượn.");
        }

        //  5. kiểm tra hạn mức thanh toán đang hoạt động của người dùng
        long activeCheckouts = bookLoanRepository.countActiveBookLoansByUser(userId);
        int maxBooksAllowed = subscription.getMaxBooksAllowed();

        if (activeCheckouts >= maxBooksAllowed) {
            throw new BookException("Bạn đã đạt đến số lượng sách tối đa được phép.");
        }

        //  6. Kiểm tra sách quá hạn
        long overdueCount = bookLoanRepository.countOverdueBookLoansByUser(userId, LocalDate.now());
        if (overdueCount > 0) {
            throw new BookException("Trước tiên, hãy trả lại cuốn sách cũ đã quá hạn.");
        }

        //  7. Tạo khoản cho mượn sách
        BookLoan bookLoan = BookLoan
                .builder()
                .user(user)
                .book(book)
                .type(BookLoanType.CHECKOUT)
                .status(BookLoanStatus.CHECKED_OUT)
                .checkoutDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(checkoutRequest.getCheckoutDays()))
                .renewalCount(0)
                .maxRenewals(2)
                .notes(checkoutRequest.getNotes())
                .isOverdue(false)
                .overdueDays(0)
                .build();

        //  8. Cập nhật số lượng bản sách hiện có
        if (!reservationFulfillment) {
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookRepository.save(book);
        }

        // 9. Lưu khoản vay sách
        BookLoan savedBookLoan = bookLoanRepository.save(bookLoan);

        return bookLoanMapper.toDTO(savedBookLoan);
    }

    @Override
    // Admin ghi nhận sách được trả, xác định tình trạng sách và tạo khoản phạt tương ứng nếu cần.
    public BookLoanDTO checkinBook(CheckinRequest checkinRequest) throws Exception {
        User admin = userService.getCurrentUser();
        if (admin.getRole() != com.library.domain.UserRole.ROLE_ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Chỉ ADMIN được xác nhận tiếp nhận sách.");
        }
        if (checkinRequest == null || checkinRequest.getBookLoanId() == null) {
            throw new BookException("Thiếu mã lượt mượn.");
        }

        BookLoan bookLoan = bookLoanRepository.findLockedById(checkinRequest.getBookLoanId())
                .orElseThrow(() -> new BookException("Không tìm thấy lượt mượn."));
        entityManager.refresh(bookLoan, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);

        // Xác nhận lặp lại chỉ đọc kết quả, không cộng hoặc trừ kho lần hai.
        if (bookLoan.getCheckedInAt() != null && !bookLoan.isActive()) {
            return bookLoanMapper.toDTO(bookLoan);
        }
        if (!bookLoan.isActive()) {
            throw new BookException("Lượt mượn này không còn hiệu lực.");
        }

        BookLoanStatus condition = checkinRequest.getCondition();
        if (condition == null) {
            condition = BookLoanStatus.RETURNED;
        }
        if (condition != BookLoanStatus.RETURNED && condition != BookLoanStatus.LOST
                && condition != BookLoanStatus.DAMAGED) {
            throw new BookException("Tình trạng sách khi trả không hợp lệ. Chọn đã trả, bị mất hoặc hư hỏng.");
        }

        LocalDateTime checkinAt = LocalDateTime.now();
        LocalDate returnDate = checkinRequest.getReceivedDate() == null
                ? checkinAt.toLocalDate() : checkinRequest.getReceivedDate();
        validateReceivedDate(bookLoan, returnDate, checkinAt.toLocalDate());
        String inspectionNote = normalizeInspectionNote(checkinRequest);
        if ((condition == BookLoanStatus.DAMAGED || condition == BookLoanStatus.LOST)
                && inspectionNote == null) {
            throw new BookException("Ghi chú kiểm tra là bắt buộc khi sách bị hư hỏng hoặc mất.");
        }
        validateDamageLevel(condition, checkinRequest.getDamageLevel());
        int actualOverdueDays = calculateOverdueDate(bookLoan.getDueDate(), returnDate);

        CheckinFinePreviewResponse finePreview = calculateFinePreview(
                bookLoan, condition, checkinRequest.getDamageLevel(), actualOverdueDays);
        if (Boolean.TRUE.equals(finePreview.getRequiresDefaultReferencePriceConfirmation())
                && !Boolean.TRUE.equals(checkinRequest.getConfirmDefaultReferencePrice())) {
            throw new BookException(
                    "Sách chưa có giá hợp lệ. ADMIN phải xác nhận dùng giá tham chiếu 100.000đ trước khi tạo phạt.");
        }

        bookLoan.setReturnDate(returnDate);
        bookLoan.setStatus(condition);
        bookLoan.setCheckedInAt(checkinAt);
        bookLoan.setCheckedInBy(admin);
        bookLoan.setInspectionNote(inspectionNote);

        // Lịch sử trả sách và khoản phạt quá hạn phải dùng cùng một ngày nhận sách.
        bookLoan.setOverdueDays(actualOverdueDays);
        bookLoan.setIsOverdue(false);

        if (condition == BookLoanStatus.RETURNED) {
            Book book = lockedBook(bookLoan.getBook().getId());
            if (book.getAvailableCopies() == null || book.getTotalCopies() == null
                    || book.getAvailableCopies() < 0
                    || book.getAvailableCopies() >= book.getTotalCopies()) {
                throw new BookException("Số bản sách trong kho không khớp; vui lòng kiểm tra tồn kho trước khi trả.");
            }
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            // Làm mới đầu sách đang khóa rồi ghi thay đổi trước để quy trình xếp hàng thấy bản vừa trả.
            // Thao tác ghi vẫn nằm trong giao dịch trả sách và sẽ được hoàn tác nếu có lỗi.
            bookRepository.saveAndFlush(book);
            reservationLifecycleService.activateNextPendingForBook(book.getId(), checkinAt);
        } else {
            // LOST/DAMAGED kết thúc lượt mượn và loại bản sách khỏi kho lưu hành.
            // Giữ nguyên số bản còn sẵn; không để bản đã loại tiếp tục chiếm tồn kho.
            // Sách hư hỏng chỉ được bổ sung lại vào kho khi ADMIN xác nhận sử dụng được.
            Book book = lockedBook(bookLoan.getBook().getId());
            if (book.getAvailableCopies() == null || book.getTotalCopies() == null
                    || book.getAvailableCopies() < 0
                    || book.getTotalCopies() <= book.getAvailableCopies()) {
                throw new BookException("Số bản sách trong kho không khớp; vui lòng kiểm tra tồn kho trước khi ghi nhận mất hoặc hư hỏng.");
            }
            book.setTotalCopies(book.getTotalCopies() - 1);
            bookRepository.save(book);
        }

        BookLoan savedBookLoan = bookLoanRepository.save(bookLoan);
        createReturnFinesIfRequired(savedBookLoan, admin, finePreview, inspectionNote);
        publishCheckinNotification(savedBookLoan);
        return bookLoanMapper.toDTO(savedBookLoan);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    // Tính trước các khoản phạt khi nhận sách để Admin xem trước khi chốt trả.
    public CheckinFinePreviewResponse previewCheckinFines(CheckinRequest checkinRequest) throws Exception {
        requireAdmin();
        if (checkinRequest == null || checkinRequest.getBookLoanId() == null) {
            throw new BookException("Thiếu mã lượt mượn.");
        }

        BookLoan bookLoan = bookLoanRepository.findById(checkinRequest.getBookLoanId())
                .orElseThrow(() -> new BookException("Không tìm thấy lượt mượn."));
        if (!bookLoan.isActive() || bookLoan.getCheckedInAt() != null) {
            throw new BookException("Lượt mượn này không còn hiệu lực.");
        }

        BookLoanStatus condition = checkinRequest.getCondition() == null
                ? BookLoanStatus.RETURNED : checkinRequest.getCondition();
        if (condition != BookLoanStatus.RETURNED && condition != BookLoanStatus.LOST
                && condition != BookLoanStatus.DAMAGED) {
            throw new BookException("Tình trạng sách khi trả không hợp lệ. Chọn đã trả, bị mất hoặc hư hỏng.");
        }
        validateDamageLevel(condition, checkinRequest.getDamageLevel());

        LocalDate receivedDate = checkinRequest.getReceivedDate() == null
                ? LocalDate.now() : checkinRequest.getReceivedDate();
        validateReceivedDate(bookLoan, receivedDate, LocalDate.now());
        int overdueDays = calculateOverdueDate(bookLoan.getDueDate(), receivedDate);

        return calculateFinePreview(bookLoan, condition, checkinRequest.getDamageLevel(), overdueDays);
    }

    // Kiểm tra mức độ hư hỏng có phù hợp với trạng thái sách được ghi nhận hay không.
    private void validateDamageLevel(BookLoanStatus condition, BookDamageLevel damageLevel)
            throws BookException {
        if (condition == BookLoanStatus.DAMAGED && damageLevel == null) {
            throw new BookException("ADMIN phải chọn mức độ hư hỏng nhẹ hoặc nặng.");
        }
        if (condition != BookLoanStatus.DAMAGED && damageLevel != null) {
            throw new BookException("Chỉ được chọn mức độ hư hỏng khi tình trạng sách là hư hỏng.");
        }
    }

    // Tính trước tiền phạt do trả trễ, mất sách hoặc làm hư sách.
    private CheckinFinePreviewResponse calculateFinePreview(
            BookLoan loan, BookLoanStatus condition, BookDamageLevel damageLevel, int overdueDays)
            throws BookException {
        boolean requiresFine = overdueDays > 0
                || condition == BookLoanStatus.DAMAGED
                || condition == BookLoanStatus.LOST;
        if (!requiresFine) {
            return CheckinFinePreviewResponse.builder()
                    .bookLoanId(loan.getId())
                    .overdueDays(overdueDays)
                    .usesDefaultReferencePrice(false)
                    .requiresDefaultReferencePriceConfirmation(false)
                    .items(List.of())
                    .totalAmount(0L)
                    .build();
        }

        BigDecimal price = loan.getBook().getPrice();
        long referencePrice;
        boolean usesDefaultPrice;
        if (price != null && price.signum() > 0) {
            try {
                referencePrice = price.setScale(0, RoundingMode.HALF_UP).longValueExact();
                usesDefaultPrice = false;
            } catch (ArithmeticException ex) {
                throw new BookException("Giá sách vượt quá phạm vi tính tiền phạt.");
            }
        } else {
            referencePrice = defaultReferencePrice;
            usesDefaultPrice = true;
        }

        List<CheckinFinePreviewResponse.Item> items = new ArrayList<>();
        if (overdueDays > 0) {
            long amount = Math.min(Math.multiplyExact((long) overdueDays, overdueDailyRate), referencePrice);
            items.add(previewItem(FineType.OVERDUE, "Quá hạn (" + overdueDays + " ngày)", amount,
                    "Phạt trả sách quá hạn " + overdueDays + " ngày."));
        }
        if (condition == BookLoanStatus.DAMAGED) {
            BigDecimal rate = damageLevel == BookDamageLevel.LIGHT ? lightDamageRate : severeDamageRate;
            long amount = BigDecimal.valueOf(referencePrice).multiply(rate)
                    .setScale(0, RoundingMode.HALF_UP).longValueExact();
            String label = damageLevel == BookDamageLevel.LIGHT ? "Hư hỏng nhẹ (25%)" : "Hư hỏng nặng (75%)";
            String reasonLabel = damageLevel == BookDamageLevel.LIGHT ? "nhẹ (25%)" : "nặng (75%)";
            items.add(previewItem(FineType.DAMAGE, label, amount,
                    "Phạt sách hư hỏng " + reasonLabel + " giá tham chiếu."));
        } else if (condition == BookLoanStatus.LOST) {
            long amount = Math.addExact(referencePrice, lossProcessingFee);
            items.add(previewItem(FineType.LOSS, "Mất sách (100% + phí xử lý)", amount,
                    "Bồi thường sách bị mất (100% giá tham chiếu + 20.000đ phí xử lý)."));
        }

        long total = 0L;
        for (CheckinFinePreviewResponse.Item item : items) {
            total = Math.addExact(total, item.getAmount());
        }
        return CheckinFinePreviewResponse.builder()
                .bookLoanId(loan.getId())
                .overdueDays(overdueDays)
                .referencePrice(referencePrice)
                .usesDefaultReferencePrice(usesDefaultPrice)
                .requiresDefaultReferencePriceConfirmation(usesDefaultPrice)
                .items(items)
                .totalAmount(total)
                .build();
    }

    // Tạo một dòng chi tiết khoản phạt dự kiến để hiển thị cho Admin.
    private CheckinFinePreviewResponse.Item previewItem(
            FineType type, String label, long amount, String reason) {
        return CheckinFinePreviewResponse.Item.builder()
                .type(type)
                .label(label)
                .amount(amount)
                .reason(reason)
                .build();
    }

    // Tạo các khoản phạt cần có khi chốt lượt trả sách.
    private void createReturnFinesIfRequired(BookLoan loan, User admin,
                                              CheckinFinePreviewResponse preview,
                                              String inspectionNote) {
        for (CheckinFinePreviewResponse.Item item : preview.getItems()) {
            createFineOnce(loan, admin, item.getType(), item.getAmount(),
                    item.getReason(), inspectionNote);
        }
    }

    // Tạo khoản phạt theo loại nếu lượt mượn chưa có khoản phạt cùng loại.
    private void createFineOnce(BookLoan loan, User admin, FineType type, long amount,
                                String reason, String notes) {
        if (amount <= 0 || fineRepository.existsByBookLoanIdAndType(loan.getId(), type)) return;
        Fine fine = fineRepository.save(Fine.builder()
                .bookLoan(loan)
                .user(loan.getUser())
                .type(type)
                .amount(amount)
                .amountPaid(0L)
                .status(FineStatus.PENDING)
                .reason(reason)
                .notes(notes)
                .processedBy(admin)
                .build());
        notificationPublisher.publish(
                loan.getUser().getId(),
                admin.getId(),
                NotificationEventType.FINE_CREATED,
                "Bạn có khoản phạt mới",
                "Khoản phạt " + typeDisplayName(type) + " trị giá " + amount
                        + " đ đã được tạo cho sách “" + loan.getBook().getTitle() + "”.",
                "/user/my-fines",
                "FINE",
                fine.getId(),
                null);
    }

    // Gửi thông báo cho người dùng sau khi Admin chốt nhận sách.
    private void publishCheckinNotification(BookLoan loan) {
        String condition = switch (loan.getStatus()) {
            case RETURNED -> "đã được nhận lại";
            case DAMAGED -> "được ghi nhận hư hỏng";
            case LOST -> "được ghi nhận bị mất";
            default -> "đã được kiểm tra";
        };
        Long adminId = loan.getCheckedInBy() == null ? null : loan.getCheckedInBy().getId();
        notificationPublisher.publish(
                loan.getUser().getId(),
                adminId,
                NotificationEventType.RETURN_CHECKED_IN,
                "ADMIN đã kiểm tra sách trả",
                "Sách “" + loan.getBook().getTitle() + "” " + condition
                        + ". Vui lòng xem chi tiết lượt mượn và khoản phạt nếu có.",
                "/user/my-loans",
                "BOOK_LOAN",
                loan.getId(),
                null);
    }

    // Đổi loại khoản phạt thành tên dễ đọc để hiển thị.
    private String typeDisplayName(FineType type) {
        return switch (type) {
            case OVERDUE -> "quá hạn";
            case DAMAGE -> "hư hỏng sách";
            case LOSS -> "mất sách";
            case PROCESSING -> "xử lý";
        };
    }

    // Kiểm tra ngày nhận sách hợp lệ và không nằm sau ngày hiện tại.
    private void validateReceivedDate(BookLoan bookLoan, LocalDate receivedDate, LocalDate today)
            throws BookException {
        LocalDate earliestReceivedDate = bookLoan.getReturnRequestedAt() == null
                ? bookLoan.getCheckoutDate()
                : bookLoan.getReturnRequestedAt().toLocalDate();
        if (receivedDate.isBefore(earliestReceivedDate)) {
            if (bookLoan.getReturnRequestedAt() != null) {
                throw new BookException("Ngày nhận sách không được trước ngày người dùng gửi yêu cầu trả.");
            }
            throw new BookException("Ngày nhận sách không được trước ngày mượn.");
        }
        if (receivedDate.isAfter(today)) {
            throw new BookException("Ngày nhận sách không được ở tương lai.");
        }
    }

    @SuppressWarnings("deprecation")
    // Chuẩn hóa ghi chú kiểm tra sách và kiểm tra giới hạn nội dung.
    private String normalizeInspectionNote(CheckinRequest request) throws BookException {
        String note = request.getInspectionNote();
        if ((note == null || note.isBlank()) && request.getNotes() != null) {
            note = request.getNotes();
        }
        if (note == null || note.isBlank()) return null;
        String normalized = note.trim();
        if (normalized.length() > 500) {
            throw new BookException("Ghi chú kiểm tra không được vượt quá 500 ký tự.");
        }
        return normalized;
    }

    @Override
    // Ghi nhận yêu cầu trả sách của người đang mượn để Admin tiếp nhận kiểm tra.
    public BookLoanDTO requestReturn(Long bookLoanId, ReturnBookRequest request) throws Exception {
        BookLoan bookLoan = returnRequestLoan(bookLoanId);
        if (bookLoan.getStatus() != BookLoanStatus.CHECKED_OUT
                && bookLoan.getStatus() != BookLoanStatus.OVERDUE) {
            throw new BookException("Chỉ có thể gửi yêu cầu trả cho lượt mượn đang hoạt động hoặc quá hạn.");
        }

        // Bấm lặp trả về chính yêu cầu đầu tiên, không đổi thời điểm hoặc ghi chú.
        if (bookLoan.isReturnPending()) {
            return bookLoanMapper.toDTO(bookLoan);
        }

        String note = request == null ? null : normalizeReturnRequestNote(request.getNote());
        bookLoan.setReturnRequestedAt(LocalDateTime.now());
        bookLoan.setReturnRequestNote(note);
        BookLoan savedBookLoan = bookLoanRepository.save(bookLoan);
        publishReturnRequestNotification(savedBookLoan);
        return bookLoanMapper.toDTO(savedBookLoan);
    }

    // Thông báo cho Admin khi người dùng gửi yêu cầu trả sách.
    private void publishReturnRequestNotification(BookLoan loan) {
        notificationPublisher.publishToRole(
                UserRole.ROLE_ADMIN,
                loan.getUser().getId(),
                NotificationEventType.RETURN_REQUESTED,
                "Có yêu cầu trả sách mới",
                loan.getUser().getFullName() + " đã gửi yêu cầu trả sách “"
                        + loan.getBook().getTitle() + "”.",
                "/admin/loans",
                "BOOK_LOAN",
                loan.getId(),
                null);
    }

    // Chuẩn hóa ghi chú đi kèm yêu cầu trả sách.
    private String normalizeReturnRequestNote(String note) throws BookException {
        if (note == null || note.isBlank()) return null;
        String normalized = note.trim();
        if (normalized.length() > 500) {
            throw new BookException("Ghi chú yêu cầu trả sách không được vượt quá 500 ký tự.");
        }
        return normalized;
    }

    @Override
    // Gia hạn lượt mượn nếu lượt mượn và gói thành viên đáp ứng điều kiện.
    public BookLoanDTO renewCheckout(RenewRequest renewalRequest) throws Exception {

        // 1. Xác thực sự tồn tại của khoản cho mượn sách
        BookLoan bookLoan = ownedLockedLoan(renewalRequest.getBookLoanId());
        if (renewalRequest.getExtensionDays() == null || renewalRequest.getExtensionDays() < 1) {
            throw new BookException("Số ngày gia hạn phải lớn hơn 0.");
        }

        if (bookLoan.isReturnPending()) {
            throw new BookException("Không thể gia hạn khi yêu cầu trả sách đang chờ xác nhận.");
        }

        //  2. Kiểm tra xem có thể gia hạn được không
        if (!bookLoan.canRenew()) {
            throw new BookException("Lượt mượn này không thể gia hạn.");
        }

        SubscriptionDTO subscription = subscriptionService
                .getUsersActiveSubscription(bookLoan.getUser().getId());
        Integer planMaxDays = subscription == null ? null : subscription.getMaxDaysPerBook();
        if (planMaxDays == null || planMaxDays < 1) {
            throw new BookException("Gói thành viên hiện tại không có hạn mức gia hạn hợp lệ.");
        }
        int maxExtensionDays = Math.min(14, planMaxDays);
        if (renewalRequest.getExtensionDays() > maxExtensionDays) {
            throw new BookException("Mỗi lần chỉ được gia hạn tối đa " + maxExtensionDays
                    + " ngày theo gói thành viên hiện tại.");
        }

        // 3. Cập nhật ngày đến hạn
        LocalDate renewedDueDate = bookLoan.getDueDate().plusDays(renewalRequest.getExtensionDays());
        if (renewedDueDate.getYear() > 9999) {
            throw new BookException("Ngày gia hạn vượt ngoài phạm vi ngày hệ thống hỗ trợ.");
        }
        bookLoan.setDueDate(renewedDueDate);

        bookLoan.setRenewalCount(bookLoan.getRenewalCount() + 1);

        bookLoan.setNotes("book renewed by user");

        BookLoan savedBookLoan = bookLoanRepository.save(bookLoan);

        return bookLoanMapper.toDTO(savedBookLoan);
    }

    @Override
    // Lấy lịch sử mượn sách của người dùng hiện tại theo trạng thái và phân trang.
    public PageResponse<BookLoanDTO> getMyBookLoans(BookLoanStatus status, int page, int size) throws Exception {
        PaginationRules.validatePageAndSize(page, size);
        User currentUser = userService.getCurrentUser();
        Page<BookLoan> bookLoanPage;

        if (status != null) {
            // Chỉ trả về các lượt mượn đang hoạt động, được sắp xếp theo ngày đến hạn
            Pageable pageable = PageRequest.of(page, size, Sort.by("dueDate").ascending());
            bookLoanPage = bookLoanRepository.findByStatusAndUser(
                    status, currentUser, pageable);
        } else {
            // Trả về toàn bộ lịch sử (bao gồm cả các mục đang hoạt động và đã trả lại),
            // được sắp xếp theo ngày tạo theo thứ tự giảm dần
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            bookLoanPage = bookLoanRepository.findByUserId(currentUser.getId(), pageable);
        }

        return convertToPageResponse(bookLoanPage);
    }

    @Override
    // Tìm lượt mượn cho màn hình quản trị theo bộ lọc và phân trang.
    public PageResponse<BookLoanDTO> getBookLoans(BookLoanSearchRequest searchRequest) {
        try { requireAdmin(); }
        catch (org.springframework.security.access.AccessDeniedException ex) { throw ex; }
        catch (Exception ex) { throw new org.springframework.security.access.AccessDeniedException("Authentication required"); }

        // 1 Xây dựng đối tượng phân trang (pageable) với các tùy chọn như sắp xếp, kích thước, v.v.
        if (searchRequest == null) {
            throw new com.library.exception.InvalidPaginationException("Thông tin tìm kiếm lượt mượn không hợp lệ.");
        }
        Pageable pageable = createPageable(
                searchRequest.getPage(),
                searchRequest.getSize(),
                searchRequest.getSortBy(),
                searchRequest.getSortDirection()
        );

        // Áp dụng toàn bộ bộ lọc trước khi phân trang; EXISTS giúp tránh lặp lượt mượn trong kết quả.
        Page<BookLoan> bookLoanPage = bookLoanRepository.searchWithFilters(
                searchRequest.getUserId(), searchRequest.getBookId(), searchRequest.getStatus(),
                searchRequest.getStartDate(), searchRequest.getEndDate(),
                Boolean.TRUE.equals(searchRequest.getOverdueOnly()),
                Boolean.TRUE.equals(searchRequest.getUnpaidFinesOnly()),
                LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")), pageable);

        // 3 Chuyển đổi các thực thể (entities)
        // thành các DTO và bao gói chúng trong một đối tượng phản hồi (response object)
        return convertToPageResponse(bookLoanPage);
    }

    @Override
    // Lấy các yêu cầu trả sách đang chờ Admin xác nhận.
    public PageResponse<BookLoanDTO> getPendingReturnRequests(int page, int size) throws Exception {
        requireAdmin();
        PaginationRules.validatePageAndSize(page, size);
        Pageable pageable = PageRequest.of(page, size);
        return convertToPageResponse(bookLoanRepository.findPendingReturnRequests(pageable));
    }


    @Override
    // Cập nhật trạng thái các lượt mượn đã quá hạn theo một lô.
    public int updateOverdueBookLoan() {
        try { requireAdmin(); }
        catch (org.springframework.security.access.AccessDeniedException ex) { throw ex; }
        catch (Exception ex) { throw new org.springframework.security.access.AccessDeniedException("Authentication required"); }
        return updateOverdueBookLoan(1000);
    }

    // Cập nhật trạng thái các lượt mượn đã quá hạn theo một lô.
    private int updateOverdueBookLoan(int batchSize) {
        LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
        Pageable pageable = PageRequest.of(0, batchSize);
        long afterId = 0;
        int updateCount = 0;
        while (true) {
            List<BookLoan> batch = bookLoanRepository.findOverdueBookLoansAfterId(today, afterId, pageable);
            if (batch.isEmpty()) break;
            for (BookLoan candidate : batch) {
                afterId = candidate.getId();
                BookLoan bookLoan = bookLoanRepository.findLockedById(afterId).orElse(null);
                if (bookLoan == null) continue;
                entityManager.refresh(bookLoan, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
                if (!bookLoan.isActive() || !bookLoan.getDueDate().isBefore(today)) continue;

                int overdueDays = calculateOverdueDate(bookLoan.getDueDate(), today);
                if (bookLoan.getStatus() != BookLoanStatus.OVERDUE
                        || !Boolean.TRUE.equals(bookLoan.getIsOverdue())
                        || !java.util.Objects.equals(bookLoan.getOverdueDays(), overdueDays)) {
                    bookLoan.setStatus(BookLoanStatus.OVERDUE);
                    bookLoan.setIsOverdue(true);
                    bookLoan.setOverdueDays(overdueDays);
                    bookLoanRepository.save(bookLoan);
                    notificationPublisher.publish(
                            bookLoan.getUser().getId(),
                            null,
                            NotificationEventType.LOAN_OVERDUE,
                            "Sách đã quá hạn trả",
                            "Sách “" + bookLoan.getBook().getTitle() + "” đã quá hạn "
                                    + overdueDays + " ngày. Vui lòng trả sách sớm.",
                            "/user/my-loans",
                            "BOOK_LOAN",
                            bookLoan.getId(),
                            null);
                    updateCount++;
                }
            }
            if (batch.size() < batchSize) break;
        }
        return updateCount;
    }

    /** Điểm gọi nội bộ cho tác vụ định kỳ; không được cung cấp qua API HTTP. */
    public int updateOverdueBookLoansAutomatically() {
        return updateOverdueBookLoan(1000);
    }

    // Kiểm tra thông số trang và sắp xếp trước khi tìm lượt mượn.
    private Pageable createPageable(Integer page,
                                    Integer size,
                                    String sortBy,
                                    String sortDirection) {
        PaginationRules.validatePageAndSize(page, size);
        String field = PaginationRules.validatedSortField(sortBy, "createdAt", BOOK_LOAN_SORT_FIELDS);
        Sort.Direction direction = PaginationRules.validatedSortDirection(sortDirection, "DESC");
        return PageRequest.of(page, size, Sort.by(direction, field));
    }

    // Chuyển các lượt mượn sang DTO và đóng gói thông tin phân trang.
    private PageResponse<BookLoanDTO> convertToPageResponse(Page<BookLoan> bookLoanPage) {
        List<BookLoanDTO> bookLoanDTOs = bookLoanPage.getContent()
                .stream()
                .map(bookLoanMapper::toDTO)
                .collect(Collectors.toList());

        return new PageResponse<>(
                bookLoanDTOs,
                bookLoanPage.getNumber(),
                bookLoanPage.getSize(),
                bookLoanPage.getTotalElements(),
                bookLoanPage.getTotalPages(),
                bookLoanPage.isLast(),
                bookLoanPage.isFirst(),
                bookLoanPage.isEmpty()
        );
    }

    // Tính số ngày quá hạn dựa trên hạn trả và ngày đối chiếu.
    public int calculateOverdueDate(LocalDate dueDate, LocalDate today) {
        if (today.isBefore(dueDate) || today.isEqual(dueDate)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(dueDate, today);
    }

}
