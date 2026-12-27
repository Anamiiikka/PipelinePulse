package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.ActiveRequest;
import com.example.Pipelinepulse.dto.PasswordRequest;
import com.example.Pipelinepulse.dto.RecruiterRequest;
import com.example.Pipelinepulse.dto.UserResponse;
import com.example.Pipelinepulse.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> getRecruiters() {
        return userService.getRecruiters();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse addRecruiter(@Valid @RequestBody RecruiterRequest request) {
        return userService.addRecruiter(request);
    }

    @PatchMapping("/{id}/active")
    public UserResponse changeActive(@PathVariable Long id, @Valid @RequestBody ActiveRequest request) {
        return userService.changeActive(id, request.getActive());
    }

    @PutMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@PathVariable Long id, @Valid @RequestBody PasswordRequest request) {
        userService.resetPassword(id, request.getPassword());
    }
}











































