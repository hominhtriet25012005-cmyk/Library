package com.library.payload.dto;

import com.library.domain.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Dữ liệu yêu cầu đặt giữ sách và thời gian người dùng được đến nhận sách. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReservationDTO {

    // Mã yêu cầu đặt giữ.
    private Long id;

    // Mã tài khoản người đặt giữ.
    private Long userId;

    // Tên người đặt giữ.
    private String userName;

    // Email người đặt giữ.
    private String userEmail;

    // Mã đầu sách được đặt giữ.
    private Long bookId;

    // Tên đầu sách được đặt giữ.
    private String bookTitle;

    // Mã ISBN của đầu sách.
    private String bookIsbn;

    // Tác giả hoặc người biên soạn của đầu sách.
    private String bookAuthor;

    // Cho biết đầu sách hiện có bản sẵn để mượn hay không.
    private Boolean isBookAvailable;

    // Trạng thái hiện tại của yêu cầu đặt giữ.
    private ReservationStatus status;

    // Thời điểm người dùng gửi yêu cầu đặt giữ.
    private LocalDateTime reservedAt;

    // Thời điểm sách sẵn sàng để người dùng đến nhận.
    private LocalDateTime availableAt;

    // Hạn cuối người dùng được đến nhận sách.
    private LocalDateTime availableUntil;

    // Thời điểm yêu cầu được hoàn tất bằng việc tạo lượt mượn.
    private LocalDateTime fulfilledAt;

    // Thời điểm yêu cầu bị hủy.
    private LocalDateTime cancelledAt;

    // Vị trí của yêu cầu trong hàng chờ, nếu đang chờ sách.
    private Integer queuePosition;

    // Cho biết hệ thống đã gửi thông báo sách sẵn sàng hay chưa.
    private Boolean notificationSent;

    // Ghi chú liên quan đến yêu cầu đặt giữ.
    private String notes;

    // Thời điểm bản ghi đặt giữ được tạo.
    private LocalDateTime createdAt;

    // Thời điểm bản ghi đặt giữ được cập nhật gần nhất.
    private LocalDateTime updatedAt;

    // Cho biết thời hạn nhận sách đã hết hay chưa; đây là giá trị tính toán.
    private boolean isExpired;

    // Cho biết người dùng hiện có thể hủy yêu cầu hay không.
    private boolean canBeCancelled;

    private Long hoursUntilExpiry; // Số giờ còn lại để nhận hàng
}
