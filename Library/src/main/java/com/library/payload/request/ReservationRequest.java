package com.library.payload.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;


/** Mã sách và ghi chú người dùng gửi khi yêu cầu đặt giữ sách. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReservationRequest {

    // Mã đầu sách muốn đặt giữ.
    @NotNull(message = "ID sách là bắt buộc")
    private Long bookId;

    // Ghi chú thêm cho yêu cầu đặt giữ, nếu có.
    private String notes;

}
