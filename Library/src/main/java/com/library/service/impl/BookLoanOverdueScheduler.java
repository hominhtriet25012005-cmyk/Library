package com.library.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Tự động chuyển các lượt mượn quá hạn bằng cùng quy trình theo lô mà Admin có thể gọi dự phòng. */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.loans.overdue.enabled", havingValue = "true", matchIfMissing = true)
public class BookLoanOverdueScheduler {

    private final BookLoanServiceImpl bookLoanService;

    @Scheduled(cron = "${app.loans.overdue.cron:0 5 0 * * *}", zone = "Asia/Ho_Chi_Minh")
    // Gọi dịch vụ cập nhật trạng thái các lượt mượn đã quá hạn.
    public void updateOverdueLoans() {
        try {
            int updated = bookLoanService.updateOverdueBookLoansAutomatically();
            log.info("Overdue loan scan completed: {} loans updated", updated);
        } catch (Exception error) {
            log.error("Overdue loan scan failed; the transaction was rolled back. Next scheduled run will retry.", error);
        }
    }
}
