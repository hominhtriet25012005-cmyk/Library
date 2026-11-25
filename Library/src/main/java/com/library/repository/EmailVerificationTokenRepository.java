package com.library.repository;

import com.library.model.EmailVerificationToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EmailVerificationTokenRepository
        extends JpaRepository<EmailVerificationToken, Long> {

    // Tìm mã xác minh email theo giá trị băm được lưu trong cơ sở dữ liệu.
    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

    // Tìm mã xác minh và tải kèm tài khoản; khóa bản ghi trong lúc xác minh để tránh dùng hai lần.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from EmailVerificationToken t join fetch t.user where t.tokenHash = :tokenHash")
    Optional<EmailVerificationToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    // Lấy mã xác minh mới nhất đã tạo cho một tài khoản.
    Optional<EmailVerificationToken> findTopByUser_IdOrderByCreatedAtDesc(Long userId);

    // Lấy các mã của tài khoản chưa được dùng và chưa bị thu hồi.
    List<EmailVerificationToken> findByUser_IdAndConsumedAtIsNullAndRevokedAtIsNull(Long userId);

    // Thu hồi các mã xác minh còn hiệu lực của tài khoản và trả về số dòng đã cập nhật.
    @Modifying(flushAutomatically = true)
    @Query("update EmailVerificationToken t set t.revokedAt = :now "
            + "where t.user.id = :userId and t.consumedAt is null and t.revokedAt is null")
    int revokeUnusedByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
