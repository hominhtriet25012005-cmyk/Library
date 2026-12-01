package com.library.service.gateway;

import com.library.configurations.ChatbotProperties;
import com.library.payload.request.ChatHistoryMessageRequest;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AiProviderClient {
    private final ChatbotProperties properties;
    private final RestClient client;

    public AiProviderClient(ChatbotProperties properties) {
        this.properties = properties;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.connectTimeoutMs());
        factory.setReadTimeout(properties.readTimeoutMs());
        client = RestClient.builder().requestFactory(factory).build();
    }

    public String generate(String systemPrompt, List<ChatHistoryMessageRequest> history,
                           String question, String libraryContext) {
        var messages = new ArrayList<Map<String, String>>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        for (var turn : history) {
            messages.add(Map.of("role", turn.role(), "content", turn.content()));
        }
        messages.add(Map.of("role", "user", "content",
                "Dữ liệu tham khảo:\n" + libraryContext + "\n\nCâu hỏi:\n" + question));
        Completion response = client.post()
                .uri(properties.baseUrl().strip().replaceAll("/+$", "") + "/chat/completions")
                .headers(headers -> headers.setBearerAuth(properties.apiKey().strip()))
                .body(Map.of("model", properties.model().strip(), "messages", messages,
                        "max_completion_tokens", properties.maxTokens(), "stream", false))
                .retrieve().body(Completion.class);
        if (response == null || response.choices() == null || response.choices().isEmpty()
                || response.choices().get(0).message() == null) {
            throw new IllegalStateException("Missing AI completion");
        }
        return response.choices().get(0).message().content();
    }

    public record Completion(List<Choice> choices) {}
    public record Choice(Message message) {}
    public record Message(String content) {}
}
