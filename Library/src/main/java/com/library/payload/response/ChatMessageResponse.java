package com.library.payload.response;

import java.util.List;

public record ChatMessageResponse(String answer, List<ChatSourceResponse> sources) {}
