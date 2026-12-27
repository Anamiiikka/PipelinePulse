package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.CandidateResponse;
import com.example.Pipelinepulse.dto.ProfileRequest;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidate/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final CandidateService candidateService;

    @GetMapping
    public CandidateResponse getProfile(@AuthenticationPrincipal User user) {
        return candidateService.getProfile(user);
    }

    @PutMapping
    public CandidateResponse updateProfile(@AuthenticationPrincipal User user,
                                           @Valid @RequestBody ProfileRequest request) {
        return candidateService.updateProfile(user, request);
    }
}
