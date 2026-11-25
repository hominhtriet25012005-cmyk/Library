package com.library.repository;

import com.library.model.SubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, Long> {

    // Kiểm tra mã gói thành viên đã tồn tại hay chưa.
    Boolean existsByPlanCode(String planCode);

    // Tìm gói thành viên theo mã gói.
    SubscriptionPlan findByPlanCode(String planCode);

    // Lấy các gói đang được mở đăng ký theo thứ tự hiển thị.
    @Query("select p from SubscriptionPlan p where p.isActive = true order by p.displayOrder asc, p.id asc")
    List<SubscriptionPlan> findSellingPlans();

    // Lấy toàn bộ gói thành viên theo thứ tự hiển thị để quản trị viên quản lý.
    @Query("select p from SubscriptionPlan p order by p.displayOrder asc, p.id asc")
    List<SubscriptionPlan> findAllPlans();

    // Kiểm tra gói đã từng được dùng trong đăng ký nào chưa.
    @Query("select case when count(s) > 0 then true else false end "
            + "from Subscription s where s.plan.id = :planId")
    boolean hasSubscriptionHistory(@org.springframework.data.repository.query.Param("planId") Long planId);


}
