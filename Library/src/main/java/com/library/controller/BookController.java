package com.library.controller;

import com.library.exception.BookException;
import com.library.payload.dto.BookDTO;
import com.library.payload.request.BookSearchRequest;
import com.library.payload.response.ApiResponse;
import com.library.payload.response.PageResponse;
import com.library.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;


    // Tạo nhiều đầu sách trong một yêu cầu.
    @PostMapping("/bulk")
    public ResponseEntity<?> createBooksBulk(
            @Valid @RequestBody List<BookDTO> bookDTOS) throws BookException {
        List<BookDTO> createdBooks = bookService.createBooksBulk(bookDTOS);

        return ResponseEntity.ok(createdBooks);
    }

    /** Cập nhật thông tin của một đầu sách theo mã. */
    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookDTO bookDTO) throws BookException {

        BookDTO updatedBook = bookService.updateBook(id, bookDTO);

        return ResponseEntity.ok(updatedBook);
    }

    /** Ngừng hoạt động đầu sách nhưng vẫn giữ dữ liệu và lịch sử liên quan. */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteBook(@PathVariable Long id) throws BookException {
        bookService.deleteBook(id);

        return ResponseEntity.ok(new ApiResponse("Đã xóa sách thành công", true));
    }

    /** Xóa vĩnh viễn đầu sách khi các ràng buộc dữ liệu cho phép. */
    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<ApiResponse> hardDeleteBook(
            @PathVariable Long id) throws BookException {
        bookService.hardDeleteBook(id);

        return ResponseEntity.ok(new ApiResponse("Đã xóa sách vĩnh viễn", true));
    }

    // Tìm danh mục sách công khai theo chủ đề, tình trạng bản sách và cách sắp xếp.
    @GetMapping
    public ResponseEntity<?> searchBooks(
            @RequestParam Map<String, String> queryParameters,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false, defaultValue = "false") Boolean availableOnly,
            @RequestParam(required = false, defaultValue = "false") Boolean unavailableOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        if (queryParameters.containsKey("activeOnly")) {
            return ResponseEntity.badRequest().body(new ApiResponse(
                    "Danh mục công khai chỉ hỗ trợ sách đang hoạt động.",
                    false,
                    "UNSUPPORTED_QUERY_PARAMETER"));
        }

        // Tạo yêu cầu tìm kiếm từ các tham số truy vấn
        BookSearchRequest searchRequest = new BookSearchRequest();
        searchRequest.setGenreId(genreId);
        searchRequest.setAvailableOnly(availableOnly);
        searchRequest.setUnavailableOnly(unavailableOnly);

        // Yêu cầu tìm kiếm
        searchRequest.setPage(page);
        searchRequest.setSize(size);
        searchRequest.setSortBy(sortBy);
        searchRequest.setSortDirection(sortDirection);

        PageResponse<BookDTO> books = bookService.searchBooksWithFilters(searchRequest);

        return ResponseEntity.ok(books);
    }

    // Tìm sách nâng cao bằng các điều kiện được gửi trong nội dung yêu cầu.
    @PostMapping("/search")
    public ResponseEntity<PageResponse<BookDTO>> advancedSearch(
            @RequestBody BookSearchRequest searchRequest) {
        PageResponse<BookDTO> books = bookService.searchBooksWithFilters(searchRequest);

        return ResponseEntity.ok(books);
    }

    // Lấy chi tiết đầu sách đang hoạt động theo mã.
    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getBook(@PathVariable Long id) {
        try {
            BookDTO book = bookService.getBookById(id);
            if (!Boolean.TRUE.equals(book.getActive())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sách đang hoạt động");
            }

            return ResponseEntity.ok(book);

        } catch (BookException error) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, error.getMessage(), error);
        }
    }

    // Trả về tổng số đầu sách đang hoạt động và số đầu sách còn bản có thể mượn.
    @GetMapping("/stats")
    public ResponseEntity<BookStatsResponse> getBookStats() {
        long totalActive = bookService.getTotalActiveBooks();
        long totalAvailable = bookService.getTotalAvailableBooks();

        BookStatsResponse stats = new BookStatsResponse(totalActive, totalAvailable);

        return ResponseEntity.ok(stats);
    }

    /** Gói hai con số thống kê sách để trả về cho giao diện. */
    public static class BookStatsResponse {
        public long totalActiveBooks;
        public long totalAvailableBooks;

        // Khởi tạo phản hồi thống kê với tổng sách hoạt động và còn bản.
        public BookStatsResponse(long totalActiveBooks, long totalAvailableBooks) {
            this.totalActiveBooks = totalActiveBooks;
            this.totalAvailableBooks = totalAvailableBooks;
        }
    }
}
