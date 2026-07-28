package org.ryu.todo.todojava.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest (
        @NotBlank String refreshToken
){
}
