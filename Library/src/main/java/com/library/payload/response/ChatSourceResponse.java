package com.library.payload.response;

public record ChatSourceResponse(String title, String url, Type type) {
    public enum Type { BOOK, POLICY }
}
