package com.library.service.impl;

import com.library.domain.ReservationStatus;
import com.library.domain.NotificationEventType;
import com.library.model.Book;
import com.library.model.Reservation;
import com.library.repository.BookRepository;
import com.library.repository.ReservationRepository;
import com.library.service.NotificationPublisher;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
public class ReservationLifecycleService {

    static final int PICKUP_WINDOW_HOURS = 72;

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final NotificationPublisher notificationPublisher;

    @PersistenceContext
    private EntityManager entityManager;

    // Chuyển lượt chờ tiếp theo thành sẵn sàng nhận khi đầu sách có bản trống.
    public Optional<Reservation> activateNextPendingForBook(Long bookId, LocalDateTime now) {
        if (bookId == null || now == null) {
            throw new IllegalArgumentException("Book ID and activation time are required");
        }

        Book book = lockBook(bookId);

        Optional<Reservation> first = Optional.empty();
        Optional<Reservation> activated;
        do {
            activated = activateNextPendingForLockedBook(book, now);
            if (first.isEmpty()) first = activated;
        } while (activated.isPresent());
        return first;
    }

    // Kích hoạt người tiếp theo trong hàng chờ khi đầu sách đã được khóa.
    private Optional<Reservation> activateNextPendingForLockedBook(Book book, LocalDateTime now) {
        List<Reservation> activeQueue = reservationRepository.findActiveQueue(book.getId());
        reorderQueue(activeQueue);
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {

            return Optional.empty();
        }

        Optional<Reservation> nextPending = activeQueue.stream()
                .filter(item -> item.getStatus() == ReservationStatus.PENDING)
                .findFirst();
        if (nextPending.isEmpty()) {

            return Optional.empty();
        }

        Reservation reservation = nextPending.get();
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
        reservation.setStatus(ReservationStatus.AVAILABLE);
        reservation.setAvailableAt(now);
        reservation.setAvailableUntil(now.plusHours(PICKUP_WINDOW_HOURS));
        reservation.setNotificationSent(false);
        reservationRepository.save(reservation);
        notificationPublisher.publish(
                reservation.getUser().getId(),
                null,
                NotificationEventType.RESERVATION_AVAILABLE,
                "Sách đặt giữ đã sẵn sàng",
                "Đã đến lượt bạn nhận sách “" + reservation.getBook().getTitle()
                        + "”. Vui lòng nhận sách trong 72 giờ.",
                "/user/my-reservations",
                "RESERVATION",
                reservation.getId(),
                null);
        reorderQueue(activeQueue);

        return Optional.of(reservation);
    }

    // Hủy các lượt đặt giữ hết hạn theo từng lô và tiếp tục hàng chờ.
    public int expireAvailableReservations(LocalDateTime now, int batchSize) {
        if (now == null || batchSize < 1) {
            throw new IllegalArgumentException("Expiry time and a positive batch size are required");
        }

        int expiredCount = 0;
        while (true) {
            List<Long> candidateIds = reservationRepository.findExpiredAvailableIds(
                    now, PageRequest.of(0, batchSize));
            if (candidateIds.isEmpty()) {
                break;
            }

            for (Long reservationId : candidateIds) {
                Optional<Reservation> snapshot = reservationRepository.findById(reservationId);
                if (snapshot.isEmpty()) {
                    continue;
                }

                Book book = lockBook(snapshot.get().getBook().getId());
                Optional<Reservation> locked = reservationRepository.findLockedById(reservationId);
                if (locked.isEmpty()) {
                    continue;
                }

                Reservation reservation = locked.get();
                if (reservation.getStatus() != ReservationStatus.AVAILABLE
                        || reservation.getAvailableUntil() == null
                        || reservation.getAvailableUntil().isAfter(now)) {
                    continue;
                }

                book.setAvailableCopies(book.getAvailableCopies() + 1);
                bookRepository.save(book);
                reservation.setStatus(ReservationStatus.EXPIRED);
                reservation.setCancelledAt(now);
                reservation.setQueuePosition(null);
                reservationRepository.save(reservation);
                notificationPublisher.publish(
                        reservation.getUser().getId(),
                        null,
                        NotificationEventType.RESERVATION_EXPIRED,
                        "Lượt đặt giữ đã hết hạn",
                        "Thời hạn nhận sách “" + reservation.getBook().getTitle()
                                + "” đã kết thúc.",
                        "/user/my-reservations",
                        "RESERVATION",
                        reservation.getId(),
                        null);
                expiredCount++;

                activateNextPendingForLockedBook(book, now);
            }

            if (candidateIds.size() < batchSize) {
                break;
            }
        }

        return expiredCount;
    }

    // Kiểm tra đầu sách có lượt đặt giữ đang sẵn sàng nhận hay không.
    public boolean hasAvailableReservationForBook(Long bookId) {
        if (bookId == null) {

            return false;
        }

        return reservationRepository.findActiveQueue(bookId).stream()
                .anyMatch(item -> item.getStatus() == ReservationStatus.AVAILABLE);
    }

    // Tìm và khóa đầu sách trước khi thay đổi hàng chờ đặt giữ.
    private Book lockBook(Long bookId) {
        Book book = bookRepository.findLockedById(bookId)
                .orElseThrow(() -> new IllegalStateException("Reservation book not found"));
        entityManager.refresh(book, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);

        return book;
    }

    // Cập nhật vị trí các lượt đặt giữ còn hoạt động trong hàng chờ.
    private void reorderQueue(List<Reservation> activeQueue) {
        int position = 1;
        for (Reservation reservation : activeQueue) {
            reservation.setQueuePosition(position++);
        }
    }
}
