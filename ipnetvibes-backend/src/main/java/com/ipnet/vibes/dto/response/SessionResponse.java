package com.ipnet.vibes.dto.response;

public record SessionResponse(String accessToken, String refreshToken, long expiresIn, String role) {

}
