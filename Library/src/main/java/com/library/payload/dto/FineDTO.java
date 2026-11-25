package com.library.payload.dto;

import com.library.domain.FineStatus;
import com.library.domain.FineType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Dữ liệu khoản phạt, số tiền đã nộp/còn nợ và lịch sử miễn hoặc thu tiền. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FineDTO {

    // Mã khoản phạt.
    private Long id;

    // Mã lượt mượn làm phát sinh khoản phạt.
    @NotNull(message = "Mã mượn sách là bắt buộc")
    private Long bookLoanId;

    // Tên đầu sách liên quan đến khoản phạt.
    private String bookTitle;

    // Mã ISBN của đầu sách liên quan.
    private String bookIsbn;

    // Mã tài khoản chịu khoản phạt.
    @NotNull(message = "ID người dùng là bắt buộc")
    private Long userId;

    // Tên người chịu khoản phạt.
    private String userName;

    // Email người chịu khoản phạt.
    private String userEmail;

    // Loại phát sinh khoản phạt, ví dụ trả trễ, mất hoặc hư sách.
    @NotNull(message = "Loại tiền phạt là bắt buộc.")
    private FineType type;

    // Tổng số tiền phạt phải nộp, tính bằng đồng.
    @NotNull(message = "Số tiền phạt là bắt buộc")
    @PositiveOrZero(message = "Số tiền phạt không được là số âm")
    private Long amount;

    // Tổng số tiền đã thanh toán cho khoản phạt.
    @PositiveOrZero(message = "Số tiền thanh toán không được là số âm")
    private Long amountPaid;

    // Số tiền còn phải thanh toán sau khi trừ số tiền đã nộp.
    private Long amountOutstanding;

    // Trạng thái thanh toán của khoản phạt.
    @NotNull(message = "Trạng thái khoản phạt là bắt buộc.")
    private FineStatus status;

    // Lý do phát sinh khoản phạt.
    private String reason;

    // Ghi chú thêm về khoản phạt.
    private String notes;

    // Mã tài khoản Admin đã miễn khoản phạt.
    private Long waivedByUserId;

    // Tên Admin đã miễn khoản phạt.
    private String waivedByUserName;

    // Thời điểm khoản phạt được miễn.
    private LocalDateTime waivedAt;

    // Lý do Admin miễn khoản phạt.
    private String waiverReason;

    // Thời điểm khoản phạt được thanh toán.
    private LocalDateTime paidAt;

    // Mã tài khoản Admin xử lý khoản thu.
    private Long processedByUserId;

    // Tên Admin xử lý khoản thu.
    private String processedByUserName;

    // Mã giao dịch dùng để đối chiếu khoản thanh toán.
    private String transactionId;

    // Thời điểm khoản phạt được tạo.
    private LocalDateTime createdAt;

    // Thời điểm khoản phạt được cập nhật gần nhất.
    private LocalDateTime updatedAt;
}
