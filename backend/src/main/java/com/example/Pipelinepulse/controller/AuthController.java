package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.config.AuthFilter;
import com.example.Pipelinepulse.dto.LoginRequest;
import com.example.Pipelinepulse.dto.RegisterRequest;
import com.example.Pipelinepulse.dto.UserResponse;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.AuthService;
import com.example.Pipelinepulse.service.CandidateService;
import com.example.Pipelinepulse.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CandidateService candidateService;
    private final JwtService jwtService;

    @Value("${app.cookie-secure}")
    private boolean cookieSecure;

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return loginResponse(authService.login(request.getEmail(), request.getPassword()));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return loginResponse(candidateService.register(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = AuthFilter.COOKIE_NAME, required = false) String token) {
        if (token != null) {
            authService.logout(token);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, createCookie("", Duration.ZERO))
                .build();
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserResponse.from(user);
    }

    private ResponseEntity<UserResponse> loginResponse(User user) {
        String token = jwtService.createToken(user.getId());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createCookie(token, JwtService.TOKEN_TIME))
                .body(UserResponse.from(user));
    }

    private String createCookie(String value, Duration maxAge) {
        return ResponseCookie.from(AuthFilter.COOKIE_NAME, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
