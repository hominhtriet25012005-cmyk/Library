package com.library.configurations;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.chatbot")
public record ChatbotProperties(boolean enabled, String baseUrl, String apiKey, String model,
        int connectTimeoutMs, int readTimeoutMs, int rateLimit, int maxChars, int maxHistory, int maxTokens) {
    @Override public String toString() {
        return "ChatbotProperties[enabled=" + enabled + "]";
    }
}
