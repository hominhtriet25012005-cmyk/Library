package com.library.payload.request;

import com.library.domain.BookLoanStatus;
import com.library.domain.BookDamageLevel;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Thông tin Admin gửi khi tiếp nhận và xác nhận tình trạng sách được trả. */
@Data
@NoArgsConstructor
public class CheckinRequest {

    // Mã lượt mượn đang được tiếp nhận trả.
    @NotNull(message = "Mã số mượn sách là bắt buộc.")
    private Long bookLoanId;

    // Kết quả kiểm tra sách: đã trả bình thường, bị mất hoặc bị hư hỏng.
    private BookLoanStatus condition = BookLoanStatus.RETURNED; // Bình thường, bị mất hoặc bị hư hỏng.

    /** Ngày thư viện thực tế nhận sách; để trống thì dùng ngày hiện tại. */
    private LocalDate receivedDate;

    // Ghi chú của Admin về tình trạng sách lúc tiếp nhận.
    @jakarta.validation.constraints.Size(max = 500,
            message = "Ghi chú kiểm tra không được vượt quá 500 ký tự.")
    private String inspectionNote;

    /** Mức độ hư hỏng; bắt buộc khi condition là DAMAGED. LIGHT tương ứng 25%, SEVERE tương ứng 75%. */
    private BookDamageLevel damageLevel;

    /**
     * Admin xác nhận cho phép dùng giá tham chiếu 100.000đ khi sách chưa có giá hợp lệ.
     * Backend vẫn tự xác định và tính số tiền cuối cùng.
     */
    private Boolean confirmDefaultReferencePrice = false;

    /** Trường cũ được giữ tạm để tương thích với giao diện trong thời gian chuyển tiếp. */
    @Deprecated
    @jakarta.validation.constraints.Size(max = 500)
    private String notes;
}
