package org.ryu.todo.todojava.auth;

import lombok.RequiredArgsConstructor;
import org.ryu.todo.todojava.auth.dto.AuthResponse;
import org.ryu.todo.todojava.auth.dto.LoginRequest;
import org.ryu.todo.todojava.auth.dto.RefreshRequest;
import org.ryu.todo.todojava.auth.dto.RegisterRequest;
import org.ryu.todo.todojava.auth.exception.ConflictException;
import org.ryu.todo.todojava.auth.exception.UnauthorizedException;
import org.ryu.todo.todojava.security.JwtService;
import org.ryu.todo.todojava.user.User;
import org.ryu.todo.todojava.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("An account with this email already exists.");
        }
        User user = User.builder()
                .email(request.email())
                .password_hash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .build();

        user = userRepository.save(user);
        return buildAuthResponse(user);
    }


    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email(),
                request.password()
        ));

        User user = userRepository.findByEmail(request.email()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        return buildAuthResponse(user);
    }

    public AuthResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();
        String email;

        try {
            email = jwtService.extractEmail(token);
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UnauthorizedException("User not found"));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());
        return new AuthResponse(accessToken,refreshToken,null,  user.getId(),user.getEmail(),user.getFullName());
    }
}
