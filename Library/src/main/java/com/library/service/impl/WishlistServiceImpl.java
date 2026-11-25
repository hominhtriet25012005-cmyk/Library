package com.library.service.impl;

import com.library.mapper.WishlistMapper;
import com.library.exception.BusinessConflictException;
import com.library.exception.ResourceNotFoundException;
import com.library.model.Book;
import com.library.model.User;
import com.library.model.Wishlist;
import com.library.payload.dto.WishlistDTO;
import com.library.payload.response.PageResponse;
import com.library.repository.BookRepository;
import com.library.repository.WishlistRepository;
import com.library.service.UserService;
import com.library.service.WishlistService;
import com.library.support.PaginationRules;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserService userService;
    private final BookRepository bookRepository;
    private final WishlistMapper wishlistMapper;

    @Override
    // Thêm đầu sách vào danh sách yêu thích của người dùng hiện tại.
    public WishlistDTO addToWishlist(Long bookId, String notes) {

        User user = userService.getCurrentUser();

        // 1. Kiểm tra đầu sách cần thêm có tồn tại.
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("BOOK_NOT_FOUND", "Không tìm thấy sách."));

        // 2. Không thêm trùng đầu sách đã có trong danh sách yêu thích.
        if (wishlistRepository.existsByUserIdAndBookId(user.getId(), bookId)) {
            throw new BusinessConflictException(
                    "WISHLIST_ITEM_EXISTS",
                    "Sách đã có trong danh sách yêu thích của bạn."
            );
        }

        // Tạo mục yêu thích mới cho người dùng hiện tại.
        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setBook(book);
        wishlist.setNotes(notes);

        Wishlist saved = wishlistRepository.save(wishlist);

        return wishlistMapper.toDTO(saved);
    }

    @Override
    // Xóa đầu sách khỏi danh sách yêu thích của người dùng hiện tại.
    public void removeFromWishlist(Long bookId) {
        User user = userService.getCurrentUser();

        Wishlist wishlist = wishlistRepository.findByUserIdAndBookId(user.getId(), bookId);

        if (wishlist == null) {
            throw new ResourceNotFoundException(
                    "WISHLIST_ITEM_NOT_FOUND",
                    "Sách không có trong danh sách yêu thích của bạn."
            );
        }

        wishlistRepository.delete(wishlist);
    }

    @Override
    // Lấy danh sách yêu thích của người dùng hiện tại theo trang.
    public PageResponse<WishlistDTO> getMyWishlist(int page, int size) {
        PaginationRules.validatePageAndSize(page, size);
        Long userId = userService.getCurrentUser().getId();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("addedAt").descending()
        );

        Page<Wishlist> wishlistPage = wishlistRepository.findByUserId(userId, pageable);

        return convertToPageResponse(wishlistPage);
    }

    // Chuyển danh sách yêu thích sang DTO và đóng gói thông tin phân trang.
    private PageResponse<WishlistDTO> convertToPageResponse(Page<Wishlist> wishlistPage) {
        List<WishlistDTO> wishlistDTOs = wishlistPage.getContent()
                .stream()
                .map(wishlistMapper::toDTO)
                .collect(Collectors.toList());

        return new PageResponse<>(
                wishlistDTOs,
                wishlistPage.getNumber(),
                wishlistPage.getSize(),
                wishlistPage.getTotalElements(),
                wishlistPage.getTotalPages(),
                wishlistPage.isLast(),
                wishlistPage.isFirst(),
                wishlistPage.isEmpty()
        );
    }
}
