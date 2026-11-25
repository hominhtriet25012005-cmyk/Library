package com.library.repository;

import com.library.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Chọn sách đang hoạt động, loại sách đang mượn/đặt giữ và các kết quả đã chọn.
    // Khi ưu tiên sở thích, chỉ lấy sách cùng thể loại với lịch sử mượn hoặc yêu thích.
    @Query("""
            select b from Book b
            where b.active = true and b.id not in :excludedIds
              and not exists (select l.id from BookLoan l where l.user.id = :userId
                  and l.book.id = b.id and l.status in :loanStatuses)
              and not exists (select r.id from Reservation r where r.user.id = :userId
                  and r.book.id = b.id and r.status in :reservationStatuses)
              and (:preferredOnly = false
                  or exists (select l.id from BookLoan l where l.user.id = :userId
                      and l.book.genre.id = b.genre.id)
                  or exists (select w.id from Wishlist w where w.user.id = :userId
                      and w.book.genre.id = b.genre.id))
            order by b.createdAt desc, b.id desc
            """)
    java.util.List<Book> findRecommendationCandidates(
            @Param("userId") Long userId,
            @Param("preferredOnly") boolean preferredOnly,
            @Param("excludedIds") java.util.Collection<Long> excludedIds,
            @Param("loanStatuses") java.util.Collection<com.library.domain.BookLoanStatus> loanStatuses,
            @Param("reservationStatuses") java.util.Collection<com.library.domain.ReservationStatus> reservationStatuses,
            Pageable pageable);

    // Tìm đầu sách theo mã và khóa bản ghi trong lúc cập nhật số lượng bản sách.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findLockedById(@Param("id") Long id);

    // Tìm đầu sách theo mã ISBN.
    Optional<Book> findByIsbn(String isbn);

    // Kiểm tra mã ISBN đã được dùng cho đầu sách khác hay chưa.
    boolean existsByIsbn(String isbn);

    // Tìm sách công khai theo từ khóa, chủ đề và tình trạng còn bản; chỉ trả sách đang hoạt động.
    @Query("select b from Book b where" +
            "(:searchTerm is null OR "+
            "lower(b.title) like lower(concat ('%', :searchTerm, '%')) OR " +
            "lower(b.author) like lower(concat ('%', :searchTerm, '%')) OR " +
            "lower(b.isbn) like lower(concat ('%', :searchTerm, '%'))) AND " +
            "(:genreId is null or b.genre.id=:genreId) AND " +
            "(:availableOnly = false Or b.availableCopies>0 ) AND " +
            "(:unavailableOnly = false Or b.availableCopies=0 ) AND " +
            "b.active = true"
    )
    Page<Book> searchBooksWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("genreId") Long genreId,
            @Param("availableOnly") boolean availableOnly,
            @Param("unavailableOnly") boolean unavailableOnly,
            Pageable pageable
    );

    // Tìm sách cho màn hình quản trị; cho phép lọc thêm theo trạng thái hoạt động.
    @Query("select b from Book b where " +
            "(:searchTerm is null or lower(b.title) like lower(concat('%', :searchTerm, '%')) " +
            "or lower(b.author) like lower(concat('%', :searchTerm, '%')) " +
            "or lower(b.isbn) like lower(concat('%', :searchTerm, '%'))) and " +
            "(:genreId is null or b.genre.id = :genreId) and " +
            "(:availableOnly = false or b.availableCopies > 0) and " +
            "(:unavailableOnly = false or b.availableCopies = 0) and " +
            "(:active is null or b.active = :active)")
    Page<Book> searchBooksForAdmin(
            @Param("searchTerm") String searchTerm,
            @Param("genreId") Long genreId,
            @Param("availableOnly") boolean availableOnly,
            @Param("unavailableOnly") boolean unavailableOnly,
            @Param("active") Boolean active,
            Pageable pageable
    );

    // Đếm số đầu sách đang hoạt động.
    long countByActiveTrue();

    // Đếm đầu sách gắn trực tiếp với chủ đề, kể cả đầu sách đã ngừng hoạt động.
    long countByGenreId(Long genreId);

    // Đếm đầu sách đang hoạt động có ít nhất một bản có thể mượn.
    @Query("select count(b) from Book b where b.availableCopies>0 and b.active=true")
    long countAvailableBooks();

}
