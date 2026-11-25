package com.library.payload.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Thông tin yêu cầu gia hạn thời gian của một lượt mượn sách. */
@Data
@NoArgsConstructor
public class RenewRequest {

    // Mã lượt mượn cần gia hạn.
    @NotNull(message = "Mã số mượn sách là bắt buộc.")
    private Long bookLoanId;

    // Số ngày gia hạn thêm; mặc định là 14 ngày nếu không truyền giá trị.
    @Min(value = 1, message = "Số ngày gia hạn phải ít nhất là 1.")
    @NotNull
    private Integer extensionDays = 14;

    // Ghi chú kèm theo yêu cầu gia hạn, nếu có.
    @jakarta.validation.constraints.Size(max = 500)
    private String notes;
}
