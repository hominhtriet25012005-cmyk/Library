package com.library.controller;

import com.library.domain.ReservationStatus;
import com.library.exception.BookException;
import com.library.payload.dto.ReservationDTO;
import com.library.payload.request.ReservationRequest;
import com.library.payload.request.ReservationSearchRequest;
import com.library.payload.response.PageResponse;
import com.library.repository.ReservationRepository;
import com.library.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    // Bạn đọc tạo yêu cầu đặt giữ một đầu sách.
    @PostMapping
    public ResponseEntity<?> createReservation(
            @Valid @RequestBody ReservationRequest reservationRequest
    ) throws Exception {

        ReservationDTO reservationDTO = reservationService
                .createReservation(reservationRequest);

        return ResponseEntity.ok(reservationDTO);
    }

    // Quản trị viên tạo yêu cầu đặt giữ thay cho tài khoản bạn đọc được chỉ định.
    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createReservationForUser(
            @PathVariable Long userId,
            @Valid @RequestBody ReservationRequest reservationRequest
    ) throws Exception {

        ReservationDTO reservation = reservationService
                .createReservationForUser(reservationRequest, userId);

        return new ResponseEntity<>(
                reservation,
                HttpStatus.CREATED
        );
    }

    // Hủy yêu cầu đặt giữ theo mã nếu trạng thái hiện tại cho phép.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelReservation(
            @PathVariable Long id
    ) throws Exception {

        ReservationDTO reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(reservation);
    }

    // Quản trị viên xác nhận đã giao sách theo yêu cầu đặt giữ và bắt đầu lượt mượn.
    @PostMapping("/{id}/fulfill")
    public ResponseEntity<?> fulfillReservation(
            @PathVariable Long id
    ) throws BookException, Exception {

        ReservationDTO reservation = reservationService.fulfillReservation(id);
        return ResponseEntity.ok(reservation);
    }

    // Bạn đọc xem các yêu cầu đặt giữ của mình và lọc theo trạng thái.
    @GetMapping("/my")
    public ResponseEntity<PageResponse<ReservationDTO>> getMyReservations(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "reservedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) throws Exception {

        ReservationSearchRequest searchRequest = new ReservationSearchRequest();
        searchRequest.setStatus(status);
        searchRequest.setActiveOnly(activeOnly);
        searchRequest.setPage(page);
        searchRequest.setSize(size);
        searchRequest.setSortBy(sortBy);
        searchRequest.setSortDirection(sortDirection);

        PageResponse<ReservationDTO> reservations = reservationService
                .getMyReservations(searchRequest);

        return ResponseEntity.ok(reservations);
    }

    // Quản trị viên tìm và lọc các yêu cầu đặt giữ trong thư viện.
    @PostMapping("/search")
    public ResponseEntity<PageResponse<ReservationDTO>> searchReservations(
            @RequestBody ReservationSearchRequest searchRequest) {
        return ResponseEntity.ok(reservationService.searchReservations(searchRequest));
    }

}
