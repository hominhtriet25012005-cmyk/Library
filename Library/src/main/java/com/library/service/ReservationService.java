package com.library.service;

import com.library.model.Reservation;
import com.library.payload.dto.ReservationDTO;
import com.library.payload.request.ReservationRequest;
import com.library.payload.request.ReservationSearchRequest;
import com.library.payload.response.PageResponse;


public interface ReservationService {

    // Tạo yêu cầu đặt giữ theo tài khoản đang đăng nhập.
    ReservationDTO createReservation(ReservationRequest reservationRequest) throws Exception;

    // Tạo yêu cầu đặt giữ thay mặt cho tài khoản được chỉ định.
    ReservationDTO createReservationForUser(ReservationRequest reservationRequest, Long userId) throws Exception;

    // Hủy lượt đặt giữ của người dùng hoặc theo quyền quản trị.
    ReservationDTO cancelReservation(Long reservationId) throws Exception;

    // Admin giao sách từ lượt đặt giữ đã đến lượt nhận.
    ReservationDTO fulfillReservation(Long reservationId) throws Exception;

    /**
     * Lấy các lượt đặt giữ của tài khoản hiện tại theo điều kiện lọc.
     * @param searchRequest tiêu chí tìm kiếm và thông tin phân trang
     * @return danh sách lượt đặt giữ đã phân trang
     */
    PageResponse<ReservationDTO> getMyReservations(ReservationSearchRequest searchRequest) throws Exception;

    // Tìm lượt đặt giữ theo bộ lọc dành cho màn hình quản trị.
    PageResponse<ReservationDTO> searchReservations(ReservationSearchRequest searchRequest);
}
