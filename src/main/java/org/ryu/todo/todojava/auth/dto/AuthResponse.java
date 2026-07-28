package org.ryu.todo.todojava.auth.dto;

public record AuthResponse (
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String email,
        String fullName
) {

    public AuthResponse(String accessToken, String refreshToken, Long userId, String email, String fullName) {
        this(accessToken, refreshToken, "Bearer", userId, email, fullName);
    }
}
