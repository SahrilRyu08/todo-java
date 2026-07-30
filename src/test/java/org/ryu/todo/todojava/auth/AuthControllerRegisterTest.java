package org.ryu.todo.todojava.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.ryu.todo.todojava.AbstractIntegrationTest;
import org.ryu.todo.todojava.auth.dto.AuthResponse;
import org.ryu.todo.todojava.auth.dto.RegisterRequest;
import org.ryu.todo.todojava.security.JwtAuthFilter;
import org.ryu.todo.todojava.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerRegisterTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    JwtService jwtService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String URL = "http://localhost:8080/api/v1/auth/register";

    private RegisterRequest validRequest() {
        return new RegisterRequest(
                "john@example.com",
                "Password123!",
                "John Doe"
                );
    }

    private AuthResponse successResponse() {
        return new AuthResponse(
                "access-token",
                "refresh-token",
                "Bearer",
                1L,
                "john@example.com",
                "John Doe"
        );
    }

    @Test
    @DisplayName("Should register successfully")
    void register_success() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(successResponse());

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should return validation error")
    void register_validation_failed() throws Exception {

        RegisterRequest request = new RegisterRequest(
                "invalid-email",
                "",
                ""
        );

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.details").isArray());

        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("Should return conflict when email already exists")
    void register_email_already_exists() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Email already registered"));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should return internal server error")
    void register_internal_server_error() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new RuntimeException("Database Error"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.code")
                        .value("INTERNAL_SERVER_ERROR"));

        verify(authService).register(any(RegisterRequest.class));
    }

}