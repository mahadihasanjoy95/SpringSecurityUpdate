package com.shadhinlab.springsecurityjwt.dto;

public record AuthResponse(String accessToken, String refreshToken, String tokenType) {
    public AuthResponse(String access, String refresh) { this(access, refresh, "Bearer"); }
}

