package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.RecruiterRequest;
import com.example.Pipelinepulse.dto.UserResponse;
import com.example.Pipelinepulse.entity.Role;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> getRecruiters() {
        List<UserResponse> result = new ArrayList<>();
        for (User user : userRepository.findByRoleOrderByName(Role.RECRUITER)) {
            result.add(UserResponse.from(user));
        }
        return result;
    }

    public List<UserResponse> getActiveStaff() {
        List<UserResponse> result = new ArrayList<>();
        for (User user : userRepository.findByActiveTrueAndRoleNotOrderByName(Role.CANDIDATE)) {
            result.add(UserResponse.from(user));
        }
        return result;
    }

    public UserResponse addRecruiter(RecruiterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.RECRUITER);
        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse changeActive(Long id, boolean active) {
        User user = findUser(id);
        user.setActive(active);
        return UserResponse.from(userRepository.save(user));
    }

    public void resetPassword(Long id, String password) {
        User user = findUser(id);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setPasswordChangedAt(Instant.now());
        userRepository.save(user);
    }

    private User findUser(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The admin account can't be changed");
        }
        return user;
    }
}
