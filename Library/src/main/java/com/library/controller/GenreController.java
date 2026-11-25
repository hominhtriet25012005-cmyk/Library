package com.library.controller;

import com.library.exception.GenreException;
import com.library.model.Genre;
import com.library.payload.dto.GenreDTO;
import com.library.payload.response.ApiResponse;
import com.library.service.GenreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService genreService;

    // Tạo chủ đề kinh sách mới.
    @PostMapping("/create")
    public ResponseEntity<GenreDTO> addGenre(@Valid @RequestBody GenreDTO genre) throws GenreException {
        GenreDTO createdGenre=genreService.createGenre(genre);

        return ResponseEntity.ok(createdGenre);
    }

    // Lấy danh sách chủ đề đang được sử dụng trong thư viện.
    @GetMapping()
    public ResponseEntity<?> getAllGenres() {
        List<GenreDTO> genres=genreService.getAllGenres();

        return ResponseEntity.ok(genres);
    }

    // Lấy thông tin một chủ đề theo mã.
    @GetMapping("/{genreId}")
    public ResponseEntity<?> getGenreById(
            @PathVariable("genreId") Long genreId
    ) throws GenreException {
        GenreDTO genres = genreService.getGenreById(genreId);

        return ResponseEntity.ok(genres);
    }

    // Cập nhật tên, mô tả hoặc thông tin khác của chủ đề.
    @PutMapping("/{genreId}")
    public ResponseEntity<?> updateGenre(
            @PathVariable("genreId") Long genreId,
            @Valid @RequestBody GenreDTO genre
    ) throws GenreException {
        GenreDTO genres = genreService.updateGenre(genreId, genre);

        return ResponseEntity.ok(genres);
    }

    // Ngừng hoạt động chủ đề nhưng vẫn giữ dữ liệu liên quan.
    @DeleteMapping("/{genreId}")
    public ResponseEntity<?> deleteGenre(
            @PathVariable("genreId") Long genreId
    ) throws GenreException {
        genreService.deleteGenre(genreId);
        ApiResponse response = new ApiResponse("Thể loại đã bị xóa - xóa mềm", true);

        return ResponseEntity.ok(response);
    }

    // Xóa vĩnh viễn chủ đề khi không còn dữ liệu phụ thuộc.
    @DeleteMapping("/{genreId}/hard")
    public ResponseEntity<?> hardDeleteGenre(
            @PathVariable("genreId") Long genreId
    ) throws GenreException {
        genreService.hardDeleteGenre(genreId);
        ApiResponse response = new ApiResponse("Đã xóa thể loại - xóa vĩnh viễn", true);

        return ResponseEntity.ok(response);
    }

    // Lấy các chủ đề cấp cao nhất, không có chủ đề cha.
    @GetMapping("/top-level")
    public ResponseEntity<?> getTopLevelGenres() {
        List<GenreDTO> genres = genreService.getTopLevelGenres();

        return ResponseEntity.ok(genres);
    }

    // Đếm số chủ đề đang hoạt động.
    @GetMapping("/count")
    public ResponseEntity<?> getTotalActiveGenres() {
        Long genres = genreService.getTotalActiveGenres();

        return ResponseEntity.ok(genres);
    }

    // Đếm số đầu sách thuộc một chủ đề.
    @GetMapping("/{id}/book-count")
    public ResponseEntity<?> getBookCountByGenres(
            @PathVariable Long id
    ) {
        Long count = genreService.getBookCountByGenre(id);

        return ResponseEntity.ok(count);
    }
}
