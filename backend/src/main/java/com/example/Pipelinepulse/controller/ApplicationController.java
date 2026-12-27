package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.*;
import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @GetMapping
    public List<ApplicationResponse> getAll(@RequestParam(required = false) Long jobId,
                                            @RequestParam(required = false) Stage stage) {
        return applicationService.getAll(jobId, stage);
    }

    @GetMapping("/{id}")
    public ApplicationDetailResponse getOne(@PathVariable Long id) {
        return applicationService.getOne(id);
    }

    @PostMapping("/{id}/next")
    public ApplicationDetailResponse moveToNextStage(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return applicationService.moveToNextStage(id, user);
    }

    @PatchMapping("/{id}/stage")
    public ApplicationDetailResponse changeStage(@PathVariable Long id, @Valid @RequestBody StageRequest request,
                                                 @AuthenticationPrincipal User user) {
        return applicationService.changeStage(id, request, user);
    }

    @GetMapping("/{id}/history")
    public List<StageHistoryResponse> getHistory(@PathVariable Long id) {
        return applicationService.getHistory(id);
    }

    @GetMapping("/{id}/updates")
    public List<CandidateUpdateResponse> getUpdates(@PathVariable Long id) {
        return applicationService.getUpdates(id);
    }

    @GetMapping("/{id}/activities")
    public List<ActivityResponse> getActivities(@PathVariable Long id) {
        return applicationService.getActivities(id);
    }

    @PostMapping("/{id}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse addActivity(@PathVariable Long id, @Valid @RequestBody ActivityRequest request,
                                        @AuthenticationPrincipal User user) {
        return applicationService.addActivity(id, request, user);
    }
}
