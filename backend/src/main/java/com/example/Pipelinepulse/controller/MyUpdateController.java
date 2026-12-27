package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.CandidateUpdateResponse;
import com.example.Pipelinepulse.dto.UnreadCountResponse;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.service.CandidateUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidate/updates")
@RequiredArgsConstructor
public class MyUpdateController {

    private final CandidateUpdateService candidateUpdateService;

    @GetMapping
    public List<CandidateUpdateResponse> getMine(@AuthenticationPrincipal User user) {
        return candidateUpdateService.getMine(user);
    }

    @GetMapping("/unread-count")
    public UnreadCountResponse getUnreadCount(@AuthenticationPrincipal User user) {
        return new UnreadCountResponse(candidateUpdateService.getUnreadCount(user));
    }

    @PostMapping("/seen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllSeen(@AuthenticationPrincipal User user) {
        candidateUpdateService.markAllSeen(user);
    }
}
