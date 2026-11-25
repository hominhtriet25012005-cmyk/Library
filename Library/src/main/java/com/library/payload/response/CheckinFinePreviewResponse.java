package com.library.payload.response;

import com.library.domain.FineType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** Bản xem trước các khoản phạt sẽ phát sinh khi Admin tiếp nhận sách trả. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinFinePreviewResponse {

    // Mã lượt mượn đang được tính trước khoản phạt.
    private Long bookLoanId;

    // Số ngày quá hạn của lượt mượn tại thời điểm xem trước.
    private Integer overdueDays;

    // Giá trị tham chiếu của sách dùng để tính khoản phạt mất/hư hỏng.
    private Long referencePrice;

    // Cho biết hệ thống đang dùng giá tham chiếu mặc định thay vì giá của sách.
    private Boolean usesDefaultReferencePrice;

    // Cho biết Admin cần xác nhận trước khi dùng giá tham chiếu mặc định hay không.
    private Boolean requiresDefaultReferencePriceConfirmation;

    // Danh sách từng khoản phạt dự kiến.
    @Builder.Default
    private List<Item> items = new ArrayList<>();

    // Tổng số tiền của tất cả khoản phạt dự kiến.
    private Long totalAmount;

    /** Một khoản phạt riêng lẻ trong bản xem trước. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        // Loại khoản phạt.
        private FineType type;

        // Nhãn dễ đọc hiển thị cho khoản phạt.
        private String label;

        // Số tiền dự kiến của khoản phạt, tính bằng đồng.
        private Long amount;

        // Giải thích căn cứ phát sinh khoản phạt.
        private String reason;
    }
}
