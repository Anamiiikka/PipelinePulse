package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.FeedbackRequest;
import com.example.Pipelinepulse.dto.InterviewRequest;
import com.example.Pipelinepulse.dto.InterviewResponse;
import com.example.Pipelinepulse.dto.UserResponse;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.InterviewService;
import com.example.Pipelinepulse.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;
    private final UserService userService;

    @GetMapping("/staff")
    public List<UserResponse> getStaff() {
        return userService.getActiveStaff();
    }

    @GetMapping("/applications/{id}/interviews")
    public List<InterviewResponse> getByApplication(@PathVariable Long id) {
        return interviewService.getByApplication(id);
    }

    @PostMapping("/applications/{id}/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse schedule(@PathVariable Long id, @Valid @RequestBody InterviewRequest request,
                                      @AuthenticationPrincipal User user) {
        return interviewService.schedule(id, request, user);
    }

    @GetMapping("/interviews/upcoming")
    public List<InterviewResponse> getUpcoming() {
        return interviewService.getUpcoming();
    }

    @GetMapping("/interviews/feedback-pending")
    public List<InterviewResponse> getFeedbackPending() {
        return interviewService.getFeedbackPending();
    }

    @PutMapping("/interviews/{id}")
    public InterviewResponse update(@PathVariable Long id, @Valid @RequestBody InterviewRequest request) {
        return interviewService.update(id, request);
    }

    @PostMapping("/interviews/{id}/cancel")
    public InterviewResponse cancel(@PathVariable Long id) {
        return interviewService.cancel(id);
    }

    @PutMapping("/interviews/{id}/feedback")
    public InterviewResponse saveFeedback(@PathVariable Long id, @Valid @RequestBody FeedbackRequest request) {
        return interviewService.saveFeedback(id, request);
    }
}
