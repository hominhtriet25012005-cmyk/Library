package com.library.service.impl;

import com.library.domain.NotificationEventType;
import com.library.model.EmailOutbox;
import com.library.model.User;
import com.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerificationEmailComposer {

    private final VerificationTokenCipher tokenCipher;
    private final EmailTemplateRenderer templateRenderer;
    private final UserRepository userRepository;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    // Tạo nội dung email xác minh từ dữ liệu email đang nằm trong hàng chờ.
    public String bodyFor(EmailOutbox outbox) {
        if (outbox.getEventType() != NotificationEventType.EMAIL_VERIFICATION) {
            return outbox.getBodyHtml();
        }
        String token = tokenCipher.decrypt(outbox.getBodyHtml());
        String baseUrl = frontendUrl == null ? "" : frontendUrl.replaceAll("/+$", "");
        String link = baseUrl + "/verify-email?token=" + token;
        String fullName = outbox.getRecipient() == null ? null
                : userRepository.findById(outbox.getRecipient().getId()).map(User::getFullName).orElse(null);
        return templateRenderer.verificationBody(
                fullName == null || fullName.isBlank() ? "bạn đọc" : fullName, link);
    }
}
