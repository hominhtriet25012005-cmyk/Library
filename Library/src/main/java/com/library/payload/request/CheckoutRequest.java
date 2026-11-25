package com.library.payload.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Thông tin Admin gửi khi tạo lượt mượn và giao sách cho người dùng. */
@Data
@NoArgsConstructor
public class CheckoutRequest {

    // Mã đầu sách sẽ được giao cho người mượn.
    @NotNull(message = "ID sách là bắt buộc.")
    private Long bookId;

    // Số ngày mượn; mặc định là 14 ngày nếu yêu cầu không truyền giá trị.
    @Min(value = 1, message = "Số ngày trả phải ít nhất là 1")
    @NotNull
    private Integer checkoutDays = 14;

    // Ghi chú kèm theo lượt mượn, nếu có.
    @jakarta.validation.constraints.Size(max = 500)
    private String notes;
}
