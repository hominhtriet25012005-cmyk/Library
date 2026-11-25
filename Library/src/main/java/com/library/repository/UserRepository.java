package com.library.repository;

import com.library.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Tìm tài khoản theo mã và khóa bản ghi trong lúc cập nhật thông tin quan trọng.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from User u where u.id = :id")
    java.util.Optional<User> findLockedById(@org.springframework.data.repository.query.Param("id") Long id);

    // Tìm tài khoản theo địa chỉ email.
    User findByEmail(String email);

    // Tìm tài khoản theo email và khóa bản ghi để tránh xử lý đồng thời.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from User u where u.email = :email")
    Optional<User> findByEmailForUpdate(
            @org.springframework.data.repository.query.Param("email") String email);

    // Lấy mã tài khoản thuộc vai trò được chỉ định theo thứ tự mã tăng dần.
    @Query("select u.id from User u where u.role = :role order by u.id")
    List<Long> findIdsByRole(@Param("role") com.library.domain.UserRole role);
}
