package com.library.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Mã khoản phạt và lý do Admin gửi khi quyết định miễn khoản phạt. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WaiveFineRequest {

    // Mã khoản phạt cần được xem xét miễn.
    @NotNull(message = "Bắt buộc phải có ID phạt")
    private Long fineId;

    // Lý do Admin quyết định miễn khoản phạt.
    @NotBlank(message = "Lý do miễn trừ là bắt buộc")
    private String reason;
}
