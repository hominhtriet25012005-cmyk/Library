package com.library.repository;

import com.library.domain.FineStatus;
import com.library.domain.FineType;
import com.library.model.Fine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {
    // Tìm khoản phạt theo mã và khóa bản ghi để tránh cập nhật đồng thời.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Fine f where f.id = :id")
    java.util.Optional<Fine> findLockedById(@Param("id") Long id);

    // Lọc khoản phạt theo người dùng, trạng thái và loại; kết quả mới nhất đứng trước.
    @Query("""
        SELECT f FROM Fine f
        WHERE (:userId IS NULL OR f.user.id = :userId)
          AND (:status IS NULL OR f.status = :status)
          AND (:type IS NULL OR f.type = :type)
        ORDER BY f.createdAt DESC
    """)
    Page<Fine> findAllWithFilters(
            @Param("userId") Long userId,
            @Param("status") FineStatus status,
            @Param("type") FineType type,
            Pageable pageable
    );

    // Lấy toàn bộ khoản phạt thuộc về một tài khoản.
    List<Fine> findByUserId(Long userId);

    // Lấy các khoản phạt của một tài khoản theo loại phạt.
    List<Fine> findByUserIdAndType(Long userId, FineType type);

    // Kiểm tra lượt mượn đã có khoản phạt thuộc loại được chỉ định hay chưa.
    boolean existsByBookLoanIdAndType(Long bookLoanId, FineType type);
}
