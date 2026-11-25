package com.library.service;

import com.library.domain.FineStatus;
import com.library.domain.FineType;
import com.library.payload.dto.FineDTO;
import com.library.payload.request.WaiveFineRequest;
import com.library.payload.response.PageResponse;
import com.library.payload.response.PaymentInitiateResponse;

import java.util.List;

public interface FineService {

    // Khởi tạo thanh toán cho khoản phạt của người dùng hiện tại.
    PaymentInitiateResponse payFine(Long fineId, String transactionId) throws Exception;

    // Admin miễn khoản phạt và ghi nhận thông tin miễn phạt.
    FineDTO waiveFine(WaiveFineRequest waiveFineRequest) throws Exception;

    // Lấy các khoản phạt của người dùng hiện tại theo trạng thái và loại.
    List<FineDTO> getMyFines(FineStatus status, FineType type) throws Exception;

    // Lấy danh sách khoản phạt cho Admin theo bộ lọc và phân trang.
    PageResponse<FineDTO> getAllFines(
            FineStatus status,
            FineType type,
            Long userId,
            int page,
            int size
    );
}
