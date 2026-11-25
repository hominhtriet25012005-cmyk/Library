package com.library.repository;

import com.library.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Payment> {
    // Tìm giao dịch của người dùng theo loại, cổng thanh toán và các trạng thái được chọn.
    java.util.List<Payment> findByUserIdAndPaymentTypeAndGatewayAndStatusInOrderByIdDesc(
            Long userId, com.library.domain.PaymentType paymentType,
            com.library.domain.PaymentGateway gateway,
            java.util.Collection<com.library.domain.PaymentStatus> statuses,
            org.springframework.data.domain.Pageable pageable);
    // Lấy và khóa mọi giao dịch đăng ký gói còn mở của người dùng sau khi khóa tài khoản,
    // kể cả giao dịch đang chờ PayOS xác nhận.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Payment p where p.user.id = :userId "
            + "and p.paymentType = 'MEMBERSHIP' and p.gateway = 'PAYOS' "
            + "and p.status in ('PENDING', 'PROCESSING') order by p.id")
    java.util.List<Payment> findOpenMembershipPaymentsForUpdate(
            @org.springframework.data.repository.query.Param("userId") Long userId);

    // Tìm giao dịch gần nhất của khoản phạt theo cổng thanh toán và trạng thái.
    java.util.Optional<Payment> findFirstByFineIdAndGatewayAndStatusInOrderByIdDesc(
            Long fineId, com.library.domain.PaymentGateway gateway,
            java.util.Collection<com.library.domain.PaymentStatus> statuses);
    // Tìm giao dịch gần nhất của gói thành viên theo cổng thanh toán và trạng thái.
    java.util.Optional<Payment> findFirstBySubscriptionIdAndGatewayAndStatusInOrderByIdDesc(
            Long subscriptionId, com.library.domain.PaymentGateway gateway,
            java.util.Collection<com.library.domain.PaymentStatus> statuses);

    // Tìm giao dịch theo mã và khóa bản ghi trong lúc đối soát hoặc cập nhật.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Payment p where p.id = :id")
    java.util.Optional<Payment> findLockedById(@org.springframework.data.repository.query.Param("id") Long id);
}
