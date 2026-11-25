package com.library.service;

import com.library.domain.BookLoanStatus;
import com.library.domain.ReservationStatus;
import com.library.mapper.BookMapper;
import com.library.model.Book;
import com.library.payload.response.BookRecommendationResponse;
import com.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookRecommendationService {
    private final BookRepository bookRepository;
    private final UserService userService;
    private final BookMapper bookMapper;

    /** Ưu tiên thể loại đã quan tâm; bổ sung sách mới nếu chưa đủ sáu cuốn. */
    @Transactional(readOnly = true)
    public List<BookRecommendationResponse> recommend() {
        Long userId = userService.getCurrentUser().getId();
        List<Long> excludedIds = new ArrayList<>(List.of(-1L));
        List<BookRecommendationResponse> result = new ArrayList<>();
        for (boolean preferredOnly : new boolean[]{true, false}) {
            int remaining = 6 - result.size();
            if (remaining == 0) break;
            List<Book> books = bookRepository.findRecommendationCandidates(
                    userId, preferredOnly, excludedIds,
                    List.of(BookLoanStatus.CHECKED_OUT, BookLoanStatus.OVERDUE),
                    List.of(ReservationStatus.PENDING, ReservationStatus.AVAILABLE),
                    PageRequest.of(0, remaining));
            for (Book book : books) {
                result.add(new BookRecommendationResponse(bookMapper.toDTO(book), preferredOnly
                        ? "Cùng thể loại với sách bạn đã mượn hoặc yêu thích"
                        : "Sách mới bổ sung vào thư viện"));
                excludedIds.add(book.getId());
            }
        }
        return result;
    }
}
