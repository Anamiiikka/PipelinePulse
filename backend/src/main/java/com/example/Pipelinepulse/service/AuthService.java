package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.entity.RevokedToken;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.repository.RevokedTokenRepository;
import com.example.Pipelinepulse.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email.trim().toLowerCase()).orElse(null);
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!user.isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account deactivated");
        }
        return user;
    }

    public void changePassword(User user, String currentPassword, String newPassword) {
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is wrong");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(Instant.now());
        userRepository.save(user);
    }

    public User getUserFromToken(String token) {
        Claims claims;
        try {
            claims = jwtService.readToken(token);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
        if (revokedTokenRepository.existsById(claims.getId())) {
            return null;
        }
        User user = userRepository.findById(Long.valueOf(claims.getSubject())).orElse(null);
        if (user == null || !user.isActive()) {
            return null;
        }
        Instant passwordChangedAt = user.getPasswordChangedAt().truncatedTo(ChronoUnit.SECONDS);
        if (claims.getIssuedAt().toInstant().isBefore(passwordChangedAt)) {
            return null;
        }
        return user;
    }

    @Transactional
    public void logout(String token) {
        revokedTokenRepository.deleteByExpiresAtBefore(Instant.now());
        Claims claims;
        try {
            claims = jwtService.readToken(token);
        } catch (JwtException | IllegalArgumentException e) {
            return;
        }
        RevokedToken revokedToken = new RevokedToken();
        revokedToken.setTokenId(claims.getId());
        revokedToken.setExpiresAt(claims.getExpiration().toInstant());
        revokedTokenRepository.save(revokedToken);
    }
}
