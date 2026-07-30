package org.ryu.todo.todojava.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.ryu.todo.todojava.AbstractIntegrationTest;
import org.ryu.todo.todojava.auth.dto.AuthResponse;
import org.ryu.todo.todojava.auth.dto.LoginRequest;
import org.ryu.todo.todojava.auth.dto.RefreshRequest;
import org.ryu.todo.todojava.auth.dto.RegisterRequest;
import org.ryu.todo.todojava.security.JwtAuthFilter;
import org.ryu.todo.todojava.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = AuthController.class
)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    JwtService jwtService;

    @Test
    @DisplayName("Register Success")
    void register_success() throws Exception {

        RegisterRequest request = new RegisterRequest(
                "john@mail.com",
                "John Doe",
                "Password123!"
        );

        AuthResponse response = new AuthResponse(
                "access-token",
                "refresh-token",
                null,
                1L,"john@mail.com","John Doe"
        );

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Login Success")
    void login_success() throws Exception {

        LoginRequest request = new LoginRequest(
                "john@mail.com",
                "Password123!"
        );

        AuthResponse response = new AuthResponse(
                "access-token",
                "refresh-token",null,
                1L,"email@example.com","example"
        );

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Refresh Success")
    void refresh_success() throws Exception {

        RefreshRequest request = new RefreshRequest(
                "refresh-token"
        );

        AuthResponse response = new AuthResponse(
                "new-access-token",
                "new-refresh-token",null,
                1L,"email@example.com","example"
        );

        when(authService.refresh(any(RefreshRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken")
                        .value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken")
                        .value("new-refresh-token"));

        verify(authService).refresh(any(RefreshRequest.class));
    }

    @Test
    void register_validation_failed() throws Exception {

        RegisterRequest request = new RegisterRequest(
                "",
                "",
                ""
        );

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_validation_failed() throws Exception {

        LoginRequest request = new LoginRequest(
                "",
                ""
        );

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refresh_validation_failed() throws Exception {

        RefreshRequest request = new RefreshRequest("");

        mockMvc.perform(post("http://localhost:8080/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

}