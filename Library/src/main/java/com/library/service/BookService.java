package com.library.service;

import com.library.exception.BookException;
import com.library.payload.dto.BookDTO;
import com.library.payload.request.BookSearchRequest;
import com.library.payload.response.PageResponse;

import java.util.List;

public interface BookService {

    // Thêm một đầu sách mới vào danh mục.
    BookDTO createBook(BookDTO bookDTO) throws BookException;

    // Thêm nhiều đầu sách trong cùng một lần thao tác.
    List<BookDTO> createBooksBulk(List<BookDTO> bookDTOList) throws BookException;

    // Lấy thông tin đầu sách theo mã.
    BookDTO getBookById(Long bookId) throws BookException;

    // Lấy thông tin đầu sách theo mã ISBN.
    BookDTO getBookByISBN(String isbn) throws BookException;

    // Cập nhật thông tin đầu sách theo mã.
    BookDTO updateBook(Long bookId, BookDTO bookDTO) throws BookException;

    // Ẩn đầu sách khỏi danh mục bằng cách tắt trạng thái hoạt động.
    void deleteBook(Long bookId) throws BookException;

    // Bật hoặc tắt trạng thái hoạt động của đầu sách.
    BookDTO setBookActive(Long bookId, boolean active) throws BookException;

    // Xóa hẳn đầu sách nếu không có dữ liệu nghiệp vụ đang tham chiếu.
    void hardDeleteBook(Long bookId) throws BookException;

    // Tìm sách công khai theo từ khóa, chủ đề, số bản còn sẵn và phân trang.
    PageResponse<BookDTO> searchBooksWithFilters(
            BookSearchRequest searchRequest
    );

    // Tìm sách cho màn hình quản trị, có thể lọc cả trạng thái hoạt động.
    PageResponse<BookDTO> searchBooksForAdmin(BookSearchRequest searchRequest);

    // Đếm tổng số đầu sách đang hoạt động.
    long getTotalActiveBooks();

    // Đếm số đầu sách đang hoạt động có bản sách sẵn để mượn.
    long getTotalAvailableBooks();
}
