package com.library.repository;

import com.library.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    // Tìm mã đặt lại mật khẩu và khóa bản ghi để mã không bị dùng đồng thời nhiều lần.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from PasswordResetToken t where t.token = :token")
    Optional<PasswordResetToken> findByTokenForUpdate(@Param("token") String token);

    // Xóa các mã đặt lại mật khẩu cũ của người dùng và trả về số mã đã xóa.
    long deleteByUserId(Long userId);

}
