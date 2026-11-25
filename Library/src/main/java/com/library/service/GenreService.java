package com.library.service;

import com.library.exception.GenreException;
import com.library.model.Genre;
import com.library.payload.dto.GenreDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GenreService {

    // Tạo chủ đề kinh sách mới.
    GenreDTO createGenre(GenreDTO genre) throws GenreException;

    // Lấy toàn bộ chủ đề để quản trị viên quản lý.
    List<GenreDTO> getAllGenres();

    // Tìm chủ đề theo mã.
    GenreDTO getGenreById(Long genreId) throws GenreException;

    // Cập nhật thông tin chủ đề.
    GenreDTO updateGenre(Long genreId, GenreDTO genre) throws GenreException;

    // Ẩn chủ đề bằng cách tắt trạng thái hoạt động.
    void deleteGenre(Long genreId) throws GenreException;

    // Xóa hẳn chủ đề nếu không còn đầu sách hoặc chủ đề con tham chiếu.
    void hardDeleteGenre(Long genreId) throws GenreException;

    // Lấy các chủ đề đang hoạt động cùng chủ đề con của chúng.
    List<GenreDTO> getAllActiveGenresWithSubGenres();

    // Lấy các chủ đề cấp cao nhất đang hoạt động.
    List<GenreDTO> getTopLevelGenres();

    // Page<GenreDTO> searchGenres(String searchTerm, Pageable pageable);

    // Đếm tổng số chủ đề đang hoạt động.
    long getTotalActiveGenres();

    // Đếm số đầu sách gắn trực tiếp với chủ đề.
    long getBookCountByGenre(Long genreId);

}
