package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.JobRequest;
import com.example.Pipelinepulse.dto.JobResponse;
import com.example.Pipelinepulse.dto.JobStatusRequest;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public List<JobResponse> getAll() {
        return jobService.getAll();
    }

    @GetMapping("/{id}")
    public JobResponse getOne(@PathVariable Long id) {
        return jobService.getOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest request, @AuthenticationPrincipal User user) {
        return jobService.create(request, user);
    }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return jobService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public JobResponse changeStatus(@PathVariable Long id, @Valid @RequestBody JobStatusRequest request) {
        return jobService.changeStatus(id, request.getStatus());
    }
}
















































