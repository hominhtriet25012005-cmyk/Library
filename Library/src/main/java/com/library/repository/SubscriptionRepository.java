package com.library.repository;

import com.library.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    // Tìm các đăng ký gói cho màn hình quản trị theo tài khoản, gói và trạng thái hoạt động.
    @EntityGraph(attributePaths = {"user", "plan"})
    @Query("select s from Subscription s where (:userId is null or s.user.id = :userId) "
            + "and (:planId is null or s.plan.id = :planId) "
            + "and (:active is null or s.isActive = :active)")
    Page<Subscription> searchAdminSubscriptions(@Param("userId") Long userId,
            @Param("planId") Long planId, @Param("active") Boolean active, Pageable pageable);
    // Tìm đăng ký chưa kích hoạt đang chờ thanh toán của người dùng và gói được chọn.
    @Query("select s from Subscription s where s.user.id = :userId and s.plan.id = :planId "
            + "and s.isActive = false and s.cancelledAt is null and "
            + "(not exists (select p.id from Payment p where p.subscription = s) "
            + "or exists (select p.id from Payment p where p.subscription = s and p.gateway = :gateway "
            + "and p.status in :statuses)) order by s.id desc")
    List<Subscription> findAwaitingPayment(@Param("userId") Long userId, @Param("planId") Long planId,
            @Param("gateway") com.library.domain.PaymentGateway gateway,
            @Param("statuses") java.util.Collection<com.library.domain.PaymentStatus> statuses,
            org.springframework.data.domain.Pageable pageable);
    // Tìm đăng ký theo mã và khóa bản ghi trong lúc cập nhật trạng thái gói.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Subscription s where s.id = :id")
    Optional<Subscription> findLockedById(@Param("id") Long id);

    // Tìm gói đang có hiệu lực của người dùng tại ngày chỉ định.
    @Query("select s from Subscription s where s.user.id = :userId AND " +
            "s.isActive = true and " +
            "s.startDate <= :today and s.endDate >= :today"
    )
    Optional<Subscription> findActiveSubscriptionByUserId(
            @Param("userId") Long userId,
            @Param("today") LocalDate today
    );

    // Kiểm tra người dùng có gói đang có hiệu lực tại ngày chỉ định hay không.
    @Query("select case when count(s) > 0 then true else false end from Subscription s "
            + "where s.user.id = :userId and s.isActive = true "
            + "and s.startDate <= :today and s.endDate >= :today")
    boolean existsCurrentActiveByUserId(@Param("userId") Long userId, @Param("today") LocalDate today);

    // Lấy và khóa đọc các gói khác đang còn hiệu lực của người dùng để đối chiếu trước khi kích hoạt.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_READ)
    @Query("select s from Subscription s where s.user.id = :userId and s.id <> :subscriptionId "
            + "and s.isActive = true and s.startDate <= :today and s.endDate >= :today")
    List<Subscription> findOtherCurrentActiveLockedByUserId(@Param("userId") Long userId,
            @Param("subscriptionId") Long subscriptionId, @Param("today") LocalDate today);

    // Lấy các gói đang được đánh dấu hoạt động nhưng đã hết hạn trước ngày chỉ định.
    @Query("select s from Subscription s where s.isActive = true " +
            "AND s.endDate < :today")
    List<Subscription> findExpiredActiveSubscriptions(
            @Param("today") LocalDate today
    );

    // Kiểm tra người dùng có đăng ký cũ hơn đã được thanh toán thành công hay chưa.
    @Query("select case when count(s) > 0 then true else false end from Subscription s "
            + "where s.user.id = :userId and s.id < :subscriptionId "
            + "and exists (select p.id from Payment p where p.subscription = s "
            + "and p.status = :successfulStatus)")
    boolean existsPreviouslyActivatedSubscription(
            @Param("userId") Long userId,
            @Param("subscriptionId") Long subscriptionId,
            @Param("successfulStatus") com.library.domain.PaymentStatus successfulStatus);

    // Lấy các gói đang hoạt động có ngày kết thúc đúng ngày chỉ định.
    @Query("select s from Subscription s where s.isActive = true and s.endDate = :endDate")
    List<Subscription> findActiveSubscriptionsEndingOn(@Param("endDate") LocalDate endDate);
}
