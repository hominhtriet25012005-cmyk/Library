package com.library.payload.request;

import java.util.List;

public record ChatMessageRequest(String message, List<ChatHistoryMessageRequest> history) {}
