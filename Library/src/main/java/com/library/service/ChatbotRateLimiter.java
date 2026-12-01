package com.library.service;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ChatbotRateLimiter {
    private static final int MAX_TRACKED_CLIENTS = 10_000;
    private final Map<String, Integer> counts = new HashMap<>();
    private long window = -1;

    public synchronized boolean allow(String address, int limit) {
        long current = System.currentTimeMillis() / 60_000;
        if (current != window) {
            counts.clear();
            window = current;
        }
        Integer count = counts.get(address);
        if (count == null && counts.size() >= MAX_TRACKED_CLIENTS) return false;
        if (count != null && count >= limit) return false;
        counts.put(address, count == null ? 1 : count + 1);
        return true;
    }
}
