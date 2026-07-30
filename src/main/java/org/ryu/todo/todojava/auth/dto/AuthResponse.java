package org.ryu.todo.todojava.auth.dto;

public record AuthResponse (
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String email,
        String fullName
) {

    public AuthResponse {
        if (tokenType == null || tokenType.isBlank()) {
            tokenType = "Bearer";
        }
    }
}
