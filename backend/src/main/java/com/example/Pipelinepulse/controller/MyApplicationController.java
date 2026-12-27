package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.ApplyRequest;
import com.example.Pipelinepulse.dto.MyApplicationResponse;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidate/applications")
@RequiredArgsConstructor
public class MyApplicationController {

    private final ApplicationService applicationService;

    @GetMapping
    public List<MyApplicationResponse> getMine(@AuthenticationPrincipal User user) {
        return applicationService.getMine(user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MyApplicationResponse apply(@AuthenticationPrincipal User user, @Valid @RequestBody ApplyRequest request) {
        return applicationService.apply(user, request);
    }
}
