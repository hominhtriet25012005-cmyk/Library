package com.library.repository;

import com.library.domain.BookLoanStatus;
import com.library.model.Book;
import com.library.model.BookLoan;
import com.library.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface BookLoanRepository extends JpaRepository<BookLoan, Long> {

    // Tìm lượt mượn theo các điều kiện tùy chọn: người dùng, sách, trạng thái, ngày mượn,
    // lượt quá hạn và lượt còn tiền phạt chưa thanh toán.
    @Query("""
        SELECT bl FROM BookLoan bl
        WHERE (:userId IS NULL OR bl.user.id = :userId)
          AND (:bookId IS NULL OR bl.book.id = :bookId)
          AND (:status IS NULL OR bl.status = :status)
          AND (:startDate IS NULL OR bl.checkoutDate >= :startDate)
          AND (:endDate IS NULL OR bl.checkoutDate <= :endDate)
          AND (:overdueOnly = false OR
               (bl.dueDate < :today AND bl.status IN ('CHECKED_OUT', 'OVERDUE')))
          AND (:unpaidFinesOnly = false OR EXISTS (
               SELECT f.id FROM Fine f WHERE f.bookLoan.id = bl.id
               AND f.status IN ('PENDING', 'PARTIALLY_PAID') AND f.amount > f.amountPaid))
        """)
    Page<BookLoan> searchWithFilters(
            @Param("userId") Long userId,
            @Param("bookId") Long bookId,
            @Param("status") BookLoanStatus status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("overdueOnly") boolean overdueOnly,
            @Param("unpaidFinesOnly") boolean unpaidFinesOnly,
            @Param("today") LocalDate today,
            Pageable pageable);

    // Tìm lượt mượn theo mã và khóa bản ghi để tránh hai thao tác cập nhật cùng lúc.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select bl from BookLoan bl where bl.id = :id")
    java.util.Optional<BookLoan> findLockedById(@Param("id") Long id);

    // Lấy các lượt mượn của một người dùng theo từng trang.
    Page<BookLoan> findByUserId(Long userId, Pageable pageable);

    // Lấy các lượt mượn theo trạng thái và tài khoản người mượn.
    Page<BookLoan> findByStatusAndUser(BookLoanStatus status, User user, Pageable pageable);

    // Lấy các lượt mượn theo trạng thái.
    Page<BookLoan> findByStatus(BookLoanStatus status, Pageable pageable);

    // Lấy các lượt mượn của một đầu sách theo từng trang.
    Page<BookLoan> findByBookId(Long bookId, Pageable pageable);

    // Lấy các yêu cầu trả sách đang chờ Admin kiểm tra, theo thứ tự gửi yêu cầu.
    @Query("SELECT bl FROM BookLoan bl " +
            "WHERE bl.returnRequestedAt IS NOT NULL AND bl.checkedInAt IS NULL " +
            "AND (bl.status = 'CHECKED_OUT' OR bl.status = 'OVERDUE') " +
            "ORDER BY bl.returnRequestedAt ASC, bl.id ASC")
    Page<BookLoan> findPendingReturnRequests(Pageable pageable);

    // Lấy toàn bộ lượt mượn của một đầu sách.
    List<BookLoan> findByBookId(Long bookId);

    // Kiểm tra người dùng có đang mượn bản sách này và chưa hoàn tất trả hay không.
    @Query("select case when count(bl) > 0 then true else false end from BookLoan bl " +
            "where bl.user.id = :userId and bl.book.id = :bookId " +
            "and (bl.status = 'CHECKED_OUT' OR bl.status = 'OVERDUE')"
    )
    boolean hasActiveCheckout(
            @Param("userId") Long userId,
            @Param("bookId") Long bookId
    );

    // Đếm số lượt mượn hiện còn trong tay người dùng, gồm đang mượn và quá hạn.
    @Query("SELECT COUNT(bl) FROM BookLoan bl WHERE bl.user.id = :userId " +
            "AND (bl.status = 'CHECKED_OUT' OR bl.status = 'OVERDUE')")
    long countActiveBookLoansByUser(@Param("userId") Long userId);

    // Đếm số lượt mượn quá hạn của người dùng tính đến ngày được truyền vào.
    @Query("SELECT COUNT(bl) FROM BookLoan bl WHERE bl.user.id = :userId " +
            "AND (bl.status = 'OVERDUE' OR (bl.status = 'CHECKED_OUT' AND bl.dueDate < :today))")
    long countOverdueBookLoansByUser(@Param("userId") Long userId, @Param("today") LocalDate today);

    // Lấy các lượt mượn đã quá hạn tính đến ngày chỉ định.
    @Query("SELECT bl FROM BookLoan bl WHERE bl.dueDate < :currentDate " +
            "AND (bl.status = 'CHECKED_OUT' OR bl.status = 'OVERDUE')")
    Page<BookLoan> findOverdueBookLoans(@Param("currentDate") LocalDate currentDate,
                                        Pageable pageable);

    // Lấy lượt quá hạn theo từng lô sau mã đã xử lý để tác vụ nền không tải toàn bộ dữ liệu.
    @Query("SELECT bl FROM BookLoan bl WHERE bl.id > :afterId AND bl.dueDate < :currentDate " +
            "AND (bl.status = 'CHECKED_OUT' OR bl.status = 'OVERDUE') ORDER BY bl.id ASC")
    List<BookLoan> findOverdueBookLoansAfterId(@Param("currentDate") LocalDate currentDate,
                                                @Param("afterId") long afterId,
                                                Pageable pageable);

    // Lấy các lượt mượn có ngày nhận sách nằm trong khoảng thời gian chỉ định.
    @Query("SELECT bl FROM BookLoan bl WHERE bl.checkoutDate BETWEEN :startDate AND :endDate")
    Page<BookLoan> findBookLoansByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    // Kiểm tra người dùng có lượt mượn cuốn sách ở đúng trạng thái được chỉ định hay không.
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, BookLoanStatus status);

    // Kiểm tra người dùng có lượt mượn cuốn sách thuộc một trong các trạng thái chỉ định hay không.
    boolean existsByUserIdAndBookIdAndStatusIn(Long userId, Long bookId,
                                                Collection<BookLoanStatus> statuses);

    // Lấy các lượt mượn đến hạn vào ngày chỉ định và đang ở một trong các trạng thái đã chọn.
    List<BookLoan> findByDueDateAndStatusIn(
            LocalDate dueDate,
            Collection<BookLoanStatus> statuses);

}
