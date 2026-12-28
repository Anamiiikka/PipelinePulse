package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.config.AuthFilter;
import com.example.Pipelinepulse.dto.ChangePasswordRequest;
import com.example.Pipelinepulse.dto.LoginRequest;
import com.example.Pipelinepulse.dto.RegisterRequest;
import com.example.Pipelinepulse.dto.UserResponse;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.AuthService;
import com.example.Pipelinepulse.service.CandidateService;
import com.example.Pipelinepulse.service.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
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
    public UserResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        User user = authService.login(request.getEmail(), request.getPassword());
        setCookie(response, jwtService.createToken(user.getId()), JwtService.TOKEN_TIME);
        return UserResponse.from(user);
    }

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        User user = candidateService.register(request);
        setCookie(response, jwtService.createToken(user.getId()), JwtService.TOKEN_TIME);
        return UserResponse.from(user);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@CookieValue(name = AuthFilter.COOKIE_NAME, required = false) String token,
                       HttpServletResponse response) {
        if (token != null) {
            authService.logout(token);
        }
        setCookie(response, "", Duration.ZERO);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserResponse.from(user);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal User user, @Valid @RequestBody ChangePasswordRequest request,
                               HttpServletResponse response) {
        authService.changePassword(user, request.getCurrentPassword(), request.getNewPassword());
        // The old token stops working, so give this browser a new one
        setCookie(response, jwtService.createToken(user.getId()), JwtService.TOKEN_TIME);
    }

    private void setCookie(HttpServletResponse response, String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(AuthFilter.COOKIE_NAME, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
