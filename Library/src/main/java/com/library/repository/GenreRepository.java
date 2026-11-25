package com.library.repository;

import com.library.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Long> {

    // Kiểm tra mã chủ đề đã được sử dụng hay chưa.
    boolean existsByCode(String code);

    // Kiểm tra mã chủ đề có thuộc bản ghi khác với mã chủ đề đang cập nhật hay không.
    boolean existsByCodeAndIdNot(String code, Long id);

    // Lấy các chủ đề đang hoạt động theo thứ tự hiển thị tăng dần.
    List<Genre> findByActiveTrueOrderByDisplayOrderAsc();

    // Lấy các chủ đề cấp cao nhất đang hoạt động theo thứ tự hiển thị tăng dần.
    List<Genre> findByParentGenreIsNullAndActiveTrueOrderByDisplayOrderAsc();

    // Lấy các chủ đề con đang hoạt động của một chủ đề cha theo thứ tự hiển thị.
    List<Genre> findByParentGenreIdAndActiveTrueOrderByDisplayOrderAsc(
            Long parentGenreId
    );

    // Đếm tổng số chủ đề đang hoạt động.
    long countByActiveTrue();

    // @Query("select count(b) from Book b where b.genre.id = :genreId")
    // long countBooksByGenre(@Param("genreId") Long genreId);
}
