package com.library.repository;

import com.library.domain.ReservationStatus;
import com.library.model.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Tìm yêu cầu đặt giữ theo mã và khóa bản ghi để tránh xử lý đồng thời.
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.id = :id")
    Optional<Reservation> findLockedById(@Param("id") Long id);

    // Lấy mã các lượt đặt giữ đã hết thời gian nhận sách để tác vụ nền xử lý theo từng lô.
    @Query("SELECT r.id FROM Reservation r WHERE r.status = 'AVAILABLE' " +
            "AND r.availableUntil IS NOT NULL AND r.availableUntil <= :now " +
            "ORDER BY r.availableUntil, r.id")
    List<Long> findExpiredAvailableIds(@Param("now") LocalDateTime now, Pageable pageable);

    // Lấy các lượt đặt giữ sắp hết thời gian nhận sách để gửi lời nhắc.
    @Query("SELECT r FROM Reservation r WHERE r.status = 'AVAILABLE' "
            + "AND r.availableUntil IS NOT NULL "
            + "AND r.availableUntil > :now AND r.availableUntil <= :reminderThreshold "
            + "ORDER BY r.availableUntil, r.id")
    List<Reservation> findPickupExpiringReservations(
            @Param("now") LocalDateTime now,
            @Param("reminderThreshold") LocalDateTime reminderThreshold);

    // Lấy hàng chờ còn hiệu lực của một đầu sách theo thời điểm đặt giữ.
    @Query("SELECT r FROM Reservation r WHERE r.book.id = :bookId " +
            "AND (r.status = 'PENDING' OR r.status = 'AVAILABLE') ORDER BY r.reservedAt, r.id")
    List<Reservation> findActiveQueue(@Param("bookId") Long bookId);



    // Kiểm tra người dùng đã có lượt đặt giữ đang chờ hoặc đã sẵn sàng nhận cuốn sách chưa.
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reservation r " +
            "WHERE r.user.id = :userId AND r.book.id = :bookId " +
            "AND (r.status = 'PENDING' OR r.status = 'AVAILABLE')")
    boolean hasActiveReservation(
            @Param("userId") Long userId,
            @Param("bookId") Long bookId);

    // Đếm số lượt đặt giữ đang chờ hoặc đã sẵn sàng nhận của người dùng.
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.user.id = :userId " +
            "AND (r.status = 'PENDING' OR r.status = 'AVAILABLE')")
    long countActiveReservationsByUser(@Param("userId") Long userId);

    // Đếm số lượt đặt giữ đang chờ của một đầu sách.
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.book.id = :bookId " +
            "AND r.status = 'PENDING'")
    long countPendingReservationsByBook(@Param("bookId") Long bookId);


    // Tìm lượt đặt giữ theo các điều kiện tùy chọn: người dùng, sách, trạng thái và còn hiệu lực.
    @Query("SELECT r FROM Reservation r WHERE " +
            "(:userId IS NULL OR r.user.id = :userId) AND " +
            "(:bookId IS NULL OR r.book.id = :bookId) AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:activeOnly = false OR (r.status = 'PENDING' OR r.status = 'AVAILABLE'))")
    Page<Reservation> searchReservationsWithFilters(
            @Param("userId") Long userId,
            @Param("bookId") Long bookId,
            @Param("status") ReservationStatus status,
            @Param("activeOnly") boolean activeOnly,
            Pageable pageable
    );
}
